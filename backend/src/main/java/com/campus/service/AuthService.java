package com.campus.service;

import com.campus.dto.AuthDtos.*;
import com.campus.entity.*;
import com.campus.repository.*;
import com.campus.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final StudentRepository students;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, StudentRepository students,
                       PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.students = students;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        String rollNumber = request.rollNumber().trim().toUpperCase(Locale.ROOT);

        if (users.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        if (students.findByRollNumber(rollNumber).isPresent()) {
            throw new IllegalArgumentException("Roll number already registered");
        }

        User user = users.save(User.builder()
                .email(email)
                .password(encoder.encode(request.password()))
                .role(Role.STUDENT)
                .enabled(true)
                .build());

        students.save(Student.builder()
                .user(user)
                .fullName(request.fullName().trim())
                .rollNumber(rollNumber)
                .department(normalizeOptional(request.department()))
                .year(normalizeOptional(request.year()))
                .phone(normalizeOptional(request.phone()))
                .build());

        return new AuthResponse(jwt.generate(user.getEmail(), user.getRole().name()),
                user.getEmail(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        User user = users.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!user.isEnabled() || !encoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return new AuthResponse(jwt.generate(user.getEmail(), user.getRole().name()),
                user.getEmail(), user.getRole().name());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
