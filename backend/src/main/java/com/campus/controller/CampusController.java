package com.campus.controller;

import com.campus.entity.Event;
import com.campus.entity.Notice;
import com.campus.service.CampusService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CampusController {
    private final CampusService service;

    public CampusController(CampusService service) {
        this.service = service;
    }

    @GetMapping("/events")
    public List<Event> events() {
        return service.events();
    }

    @PostMapping("/admin/events")
    public Event createEvent(@Valid @RequestBody Event event) {
        return service.createEvent(event);
    }

    @PutMapping("/admin/events/{id}")
    public Event updateEvent(@PathVariable Long id, @Valid @RequestBody Event event) {
        return service.updateEvent(id, event);
    }

    @DeleteMapping("/admin/events/{id}")
    public void deleteEvent(@PathVariable Long id) {
        service.deleteEvent(id);
    }

    @GetMapping("/notices")
    public List<Notice> notices() {
        return service.notices();
    }

    @PostMapping("/admin/notices")
    public Notice createNotice(@Valid @RequestBody Notice notice) {
        return service.createNotice(notice);
    }

    @PutMapping("/admin/notices/{id}")
    public Notice updateNotice(@PathVariable Long id, @Valid @RequestBody Notice notice) {
        return service.updateNotice(id, notice);
    }

    @DeleteMapping("/admin/notices/{id}")
    public void deleteNotice(@PathVariable Long id) {
        service.deleteNotice(id);
    }
}
