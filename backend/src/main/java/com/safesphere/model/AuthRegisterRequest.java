package com.safesphere.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthRegisterRequest(
        @NotBlank(message = "Full name is required")
        String fullName,
        @Email(message = "Valid email is required")
        @NotBlank(message = "Email is required")
        String email,
        @NotBlank(message = "Password is required")
        String password,
        @NotBlank(message = "Guardian phone is required")
        String guardianPhone,
        @NotBlank(message = "Home zone is required")
        String homeZone
) {
}
