package com.campus.service;

import com.campus.dto.AuthDtos.*;
import com.campus.entity.*;
import com.campus.repository.*;
import com.campus.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository users;
    @Mock StudentRepository students;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;
    @InjectMocks AuthService service;

    @Test
    void loginReturnsToken() {
        User user = User.builder().id(1L).email("s@test.com").password("hash")
                .role(Role.STUDENT).enabled(true).build();
        when(users.findByEmail("s@test.com")).thenReturn(Optional.of(user));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(jwt.generate("s@test.com", "STUDENT")).thenReturn("token");

        assertEquals("token", service.login(new LoginRequest("s@test.com", "secret")).token());
    }

    @Test
    void loginRejectsDisabledAccount() {
        User user = User.builder().email("disabled@test.com").password("hash")
                .role(Role.STUDENT).enabled(false).build();
        when(users.findByEmail("disabled@test.com")).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class,
                () -> service.login(new LoginRequest("disabled@test.com", "secret")));
        verify(encoder, never()).matches(any(), any());
        verify(jwt, never()).generate(any(), any());
    }

    @Test
    void loginNormalizesEmail() {
        User user = User.builder().email("student@test.com").password("hash")
                .role(Role.STUDENT).enabled(true).build();
        when(users.findByEmail("student@test.com")).thenReturn(Optional.of(user));
        when(encoder.matches("secret", "hash")).thenReturn(true);
        when(jwt.generate("student@test.com", "STUDENT")).thenReturn("token");

        assertEquals("token", service.login(new LoginRequest("STUDENT@TEST.COM", "secret")).token());
    }

    @Test
    void registrationNormalizesEmailAndRollNumber() {
        when(users.findByEmail("student@test.com")).thenReturn(Optional.empty());
        when(students.findByRollNumber("R-123")).thenReturn(Optional.empty());
        when(encoder.encode("StrongPass123")).thenReturn("hashed-password");
        when(users.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(students.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwt.generate("student@test.com", "STUDENT")).thenReturn("token");

        AuthResponse response = service.register(new RegisterRequest(
                "STUDENT@TEST.COM", "StrongPass123", " Student Name ",
                "r-123", " CSE ", "3", null
        ));

        assertEquals("student@test.com", response.email());
        assertEquals("token", response.token());
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(users).save(userCaptor.capture());
        assertEquals("student@test.com", userCaptor.getValue().getEmail());
        assertEquals("hashed-password", userCaptor.getValue().getPassword());
        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(students).save(studentCaptor.capture());
        assertEquals("R-123", studentCaptor.getValue().getRollNumber());
        assertEquals("Student Name", studentCaptor.getValue().getFullName());
        assertEquals("CSE", studentCaptor.getValue().getDepartment());
    }

    @Test
    void duplicateEmailRejected() {
        when(users.findByEmail("s@test.com")).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> service.register(
                new RegisterRequest("s@test.com", "secret", "A", "R1", "C", "3", "9")
        ));
    }
}
