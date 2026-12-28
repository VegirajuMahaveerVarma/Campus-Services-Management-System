package com.campus.service;

import com.campus.entity.*;
import com.campus.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CampusService {
    private final EventRepository events;
    private final NoticeRepository notices;
    private final NotificationService notifications;
    private final EventRegistrationRepository registrations;

    public CampusService(EventRepository events, NoticeRepository notices,
                         NotificationService notifications, EventRegistrationRepository registrations) {
        this.events = events;
        this.notices = notices;
        this.notifications = notifications;
        this.registrations = registrations;
    }

    public List<Event> events() {
        return events.findAllByOrderByEventDateAsc();
    }

    @Transactional
    public Event createEvent(Event input) {
        input.setId(null);
        Event saved = events.save(input);
        notifications.notifyAllStudents("New campus event", saved.getTitle(), "EVENT");
        return saved;
    }

    @Transactional
    public Event updateEvent(Long id, Event input) {
        Event existing = events.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Event not found"));
        existing.setTitle(input.getTitle().trim());
        existing.setDescription(input.getDescription());
        existing.setEventDate(input.getEventDate());
        existing.setVenue(input.getVenue());
        existing.setOrganizer(input.getOrganizer());
        return events.save(existing);
    }

    @Transactional
    public void deleteEvent(Long id) {
        if (!events.existsById(id)) {
            throw new NoSuchElementException("Event not found");
        }
        registrations.deleteByEventId(id);
        events.deleteById(id);
    }

    public List<Notice> notices() {
        return notices.findByActiveTrueOrderByPublishedAtDesc();
    }

    @Transactional
    public Notice createNotice(Notice input) {
        input.setId(null);
        Notice saved = notices.save(input);
        notifications.notifyAllStudents("New campus notice", saved.getTitle(), "NOTICE");
        return saved;
    }

    @Transactional
    public Notice updateNotice(Long id, Notice input) {
        Notice existing = notices.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Notice not found"));
        existing.setTitle(input.getTitle().trim());
        existing.setContent(input.getContent());
        existing.setCategory(input.getCategory());
        existing.setActive(input.isActive());
        return notices.save(existing);
    }

    @Transactional
    public void deleteNotice(Long id) {
        if (!notices.existsById(id)) {
            throw new NoSuchElementException("Notice not found");
        }
        notices.deleteById(id);
    }
}
