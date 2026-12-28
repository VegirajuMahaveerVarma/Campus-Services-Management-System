package com.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public final class EventRegistrationDtos {
    private EventRegistrationDtos() {
    }

    public record CreateRequest(
            @NotBlank @Pattern(regexp = "[0-9+() -]{7,20}") String phone
    ) {
    }

    public record Response(
            Long id,
            Long eventId,
            String eventTitle,
            String fullName,
            String email,
            String phone,
            String rollNumber,
            LocalDateTime registeredAt
    ) {
    }
}
