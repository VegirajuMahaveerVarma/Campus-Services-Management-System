package com.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class ComplaintDtos {
    private ComplaintDtos() {}

    public record CreateRequest(
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 3000) String description,
            @Size(max = 60) String category
    ) {}

    public record StatusRequest(
            @NotBlank @Pattern(regexp = "(?i)OPEN|IN_PROGRESS|RESOLVED|CLOSED",
                    message = "Status must be OPEN, IN_PROGRESS, RESOLVED or CLOSED")
            String status
    ) {}
}
