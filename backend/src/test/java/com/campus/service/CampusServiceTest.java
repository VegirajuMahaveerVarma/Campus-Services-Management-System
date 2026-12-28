package com.campus.service;

import com.campus.entity.Event;
import com.campus.entity.Notice;
import com.campus.repository.EventRegistrationRepository;
import com.campus.repository.EventRepository;
import com.campus.repository.NoticeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CampusServiceTest {
    @Mock EventRepository events;
    @Mock NoticeRepository notices;
    @Mock NotificationService notifications;
    @Mock EventRegistrationRepository registrations;
    @InjectMocks CampusService service;

    @Test
    void updateEventDoesNotCreateMissingRecord() {
        when(events.findById(404L)).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class, () ->
                service.updateEvent(404L, Event.builder()
                        .title("Replacement")
                        .eventDate(LocalDateTime.now().plusDays(1))
                        .build()));

        verify(events, never()).save(any(Event.class));
    }

    @Test
    void updateEventChangesExistingRecordWithoutReplacingItsIdentity() {
        Event existing = Event.builder()
                .id(9L)
                .title("Old title")
                .description("Old description")
                .eventDate(LocalDateTime.now().plusDays(2))
                .venue("Old venue")
                .organizer("Club")
                .build();
        when(events.findById(9L)).thenReturn(Optional.of(existing));
        when(events.save(existing)).thenReturn(existing);

        Event result = service.updateEvent(9L, Event.builder()
                .id(700L)
                .title("  New title  ")
                .description("New description")
                .eventDate(LocalDateTime.now().plusDays(3))
                .venue("New venue")
                .organizer("Student Society")
                .build());

        assertEquals(9L, result.getId());
        assertEquals("New title", result.getTitle());
        assertEquals("New description", result.getDescription());
        assertEquals("New venue", result.getVenue());
        verify(events).save(existing);
        verify(notifications, never()).notifyAllStudents(any(), any(), any());
    }

    @Test
    void updateNoticeReturnsNotFoundInsteadOfInserting() {
        when(notices.findById(100L)).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class, () ->
                service.updateNotice(100L, Notice.builder()
                        .title("Notice")
                        .content("Content")
                        .build()));

        verify(notices, never()).save(any(Notice.class));
    }
}
