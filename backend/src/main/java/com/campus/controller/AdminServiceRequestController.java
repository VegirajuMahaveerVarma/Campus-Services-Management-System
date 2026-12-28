package com.campus.controller;

import com.campus.dto.ServiceRequestDtos.Response;
import com.campus.dto.ServiceRequestDtos.UpdateStatusRequest;
import com.campus.service.StudentServiceRequestService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/service-requests")
@PreAuthorize("hasRole('ADMIN')")
public class AdminServiceRequestController {
    private final StudentServiceRequestService service;

    public AdminServiceRequestController(StudentServiceRequestService service) {
        this.service = service;
    }

    @GetMapping
    public List<Response> all() {
        return service.all();
    }

    @PutMapping("/{id}/status")
    public Response updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request
    ) {
        return service.updateStatus(id, request);
    }
}
