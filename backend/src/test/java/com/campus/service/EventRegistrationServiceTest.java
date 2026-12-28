package com.campus.service;

import com.campus.dto.EventRegistrationDtos.CreateRequest;
import com.campus.entity.Event;
import com.campus.entity.EventRegistration;
import com.campus.entity.Role;
import com.campus.entity.Student;
import com.campus.entity.User;
import com.campus.repository.EventRegistrationRepository;
import com.campus.repository.EventRepository;
import com.campus.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventRegistrationServiceTest {
    @Mock EventRegistrationRepository registrations;
    @Mock EventRepository events;
    @Mock StudentRepository students;
    @Mock NotificationService notifications;
    @InjectMocks EventRegistrationService service;

    @Test
    void registrationUsesAuthenticatedStudentDetailsAndNotifiesStudent() {
        User user = User.builder().id(2L).email("student@example.com").role(Role.STUDENT).build();
        Student student = Student.builder()
                .id(3L).user(user).fullName("Test Student").rollNumber("R123").build();
        Event event = Event.builder().id(5L).title("Campus Tech Day").eventDate(LocalDateTime.now().plusDays(5)).build();

        when(events.findById(5L)).thenReturn(Optional.of(event));
        when(students.findByUserEmail("student@example.com")).thenReturn(Optional.of(student));
        when(registrations.save(any(EventRegistration.class))).thenAnswer(invocation -> {
            EventRegistration saved = invocation.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        var response = service.register(5L, "student@example.com", new CreateRequest("9876543210"));

        assertEquals(7L, response.id());
        assertEquals("Test Student", response.fullName());
        assertEquals("student@example.com", response.email());
        assertEquals("R123", response.rollNumber());
        assertEquals("9876543210", response.phone());
        verify(notifications).notifyUser(
                eq(user),
                eq("Event registration confirmed"),
                contains("Campus Tech Day"),
                eq("EVENT_REGISTRATION")
        );
    }

    @Test
    void duplicateRegistrationIsRejected() {
        User user = User.builder().email("student@example.com").role(Role.STUDENT).build();
        Student student = Student.builder().user(user).fullName("Test Student").rollNumber("R123").build();
        Event event = Event.builder().id(5L).title("Campus Tech Day").eventDate(LocalDateTime.now().plusDays(5)).build();

        when(events.findById(5L)).thenReturn(Optional.of(event));
        when(students.findByUserEmail("student@example.com")).thenReturn(Optional.of(student));
        when(registrations.existsByEventIdAndEmail(5L, "student@example.com")).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.register(5L, "student@example.com", new CreateRequest("9876543210"))
        );
        verify(registrations, never()).save(any());
    }

    @Test
    void missingStudentProfileIsRejected() {
        when(events.findById(5L)).thenReturn(Optional.of(Event.builder().id(5L).title("Campus Tech Day").eventDate(LocalDateTime.now().plusDays(5)).build()));
        when(students.findByUserEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(
                java.util.NoSuchElementException.class,
                () -> service.register(5L, "missing@example.com", new CreateRequest("9876543210"))
        );
        verify(registrations, never()).save(any());
    }
    @Test
    void registrationForPastEventIsRejected() {
        Event event = Event.builder()
                .id(5L)
                .title("Past Event")
                .eventDate(LocalDateTime.now().minusDays(1))
                .build();
        when(events.findById(5L)).thenReturn(Optional.of(event));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.register(5L, "student@example.com", new CreateRequest("9876543210"))
        );
        verify(students, never()).findByUserEmail(any());
        verify(registrations, never()).save(any());
    }

}
