package com.campus.service;

import com.campus.dto.EventRegistrationDtos.CreateRequest;
import com.campus.dto.EventRegistrationDtos.Response;
import com.campus.entity.Event;
import com.campus.entity.EventRegistration;
import com.campus.entity.Student;
import com.campus.repository.EventRegistrationRepository;
import com.campus.repository.EventRepository;
import com.campus.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.time.LocalDateTime;

@Service
public class EventRegistrationService {
    private final EventRegistrationRepository registrations;
    private final EventRepository events;
    private final StudentRepository students;
    private final NotificationService notifications;

    public EventRegistrationService(
            EventRegistrationRepository registrations,
            EventRepository events,
            StudentRepository students,
            NotificationService notifications
    ) {
        this.registrations = registrations;
        this.events = events;
        this.students = students;
        this.notifications = notifications;
    }

    @Transactional
    public Response register(Long eventId, String email, CreateRequest request) {
        Event event = events.findById(eventId)
                .orElseThrow(() -> new NoSuchElementException("Event not found"));
        if (event.getEventDate() == null || !event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Registration is closed for this event");
        }
        Student student = students.findByUserEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Student profile not found"));

        String normalizedEmail = student.getUser().getEmail().trim().toLowerCase(Locale.ROOT);
        String normalizedRoll = student.getRollNumber().trim().toUpperCase(Locale.ROOT);
        if (registrations.existsByEventIdAndEmail(eventId, normalizedEmail)
                || registrations.existsByEventIdAndRollNumber(eventId, normalizedRoll)) {
            throw new IllegalArgumentException("You are already registered for this event");
        }

        EventRegistration saved = registrations.save(EventRegistration.builder()
                .event(event)
                .fullName(student.getFullName())
                .email(normalizedEmail)
                .phone(request.phone().trim())
                .rollNumber(normalizedRoll)
                .build());

        notifications.notifyUser(
                student.getUser(),
                "Event registration confirmed",
                "Your registration for " + event.getTitle() + " is confirmed.",
                "EVENT_REGISTRATION"
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<Response> mine(String email) {
        return registrations.findByEmailOrderByRegisteredAtDesc(email.trim().toLowerCase(Locale.ROOT))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Response> list(Long eventId) {
        if (!events.existsById(eventId)) {
            throw new NoSuchElementException("Event not found");
        }
        return registrations.findByEventIdOrderByRegisteredAtDesc(eventId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Response toResponse(EventRegistration registration) {
        return new Response(
                registration.getId(),
                registration.getEvent().getId(),
                registration.getEvent().getTitle(),
                registration.getFullName(),
                registration.getEmail(),
                registration.getPhone(),
                registration.getRollNumber(),
                registration.getRegisteredAt()
        );
    }
}
