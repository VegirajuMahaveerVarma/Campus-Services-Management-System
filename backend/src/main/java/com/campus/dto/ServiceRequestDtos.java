package com.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class ServiceRequestDtos {
    private ServiceRequestDtos() {}

    public record CreateRequest(
            @NotBlank @Size(max = 120) String serviceType,
            @Size(max = 2000) String details
    ) {}

    public record UpdateStatusRequest(
            @NotBlank @Pattern(regexp = "(?i)SUBMITTED|IN_REVIEW|APPROVED|REJECTED|COMPLETED",
                    message = "Status must be SUBMITTED, IN_REVIEW, APPROVED, REJECTED or COMPLETED")
            String status,
            @Size(max = 1000) String adminRemarks
    ) {}

    public record Response(
            Long id,
            String serviceType,
            String details,
            String status,
            String adminRemarks,
            String studentEmail,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}
}
