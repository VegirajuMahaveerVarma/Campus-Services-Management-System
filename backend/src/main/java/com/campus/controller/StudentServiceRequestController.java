package com.campus.controller;

import com.campus.dto.ServiceRequestDtos.CreateRequest;
import com.campus.dto.ServiceRequestDtos.Response;
import com.campus.service.StudentServiceRequestService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-requests")
@PreAuthorize("hasRole('STUDENT')")
public class StudentServiceRequestController {
    private final StudentServiceRequestService service;

    public StudentServiceRequestController(StudentServiceRequestService service) {
        this.service = service;
    }

    @PostMapping
    public Response create(Authentication authentication, @Valid @RequestBody CreateRequest request) {
        return service.create(authentication.getName(), request);
    }

    @GetMapping("/my")
    public List<Response> mine(Authentication authentication) {
        return service.mine(authentication.getName());
    }
}
