package com.campus.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank @Email @Size(max = 100) String email,
            @NotBlank @Size(max = 72) String password
    ) {}

    public record RegisterRequest(
            @NotBlank @Email @Size(max = 100) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Size(max = 40) String rollNumber,
            @Size(max = 100) String department,
            @Size(max = 30) String year,
            @Size(max = 20) String phone
    ) {}

    public record AuthResponse(String token, String email, String role) {}
}
