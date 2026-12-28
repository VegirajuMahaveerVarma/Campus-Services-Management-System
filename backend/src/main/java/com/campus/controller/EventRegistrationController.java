package com.campus.controller;

import com.campus.dto.EventRegistrationDtos.CreateRequest;
import com.campus.dto.EventRegistrationDtos.Response;
import com.campus.service.EventRegistrationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventRegistrationController {
    private final EventRegistrationService service;

    public EventRegistrationController(EventRegistrationService service) {
        this.service = service;
    }

    @PostMapping("/{eventId}/registrations")
    @PreAuthorize("hasRole('STUDENT')")
    public Response register(
            @PathVariable Long eventId,
            Authentication authentication,
            @Valid @RequestBody CreateRequest request
    ) {
        return service.register(eventId, authentication.getName(), request);
    }

    @GetMapping("/my-registrations")
    @PreAuthorize("hasRole('STUDENT')")
    public List<Response> myRegistrations(Authentication authentication) {
        return service.mine(authentication.getName());
    }

    @GetMapping("/{eventId}/registrations")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Response> registrations(@PathVariable Long eventId) {
        return service.list(eventId);
    }
}
