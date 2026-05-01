package com.safesphere.model;

import jakarta.validation.constraints.NotBlank;

public record SafetyAlertRequest(
        @NotBlank(message = "Location is required")
        String location,
        @NotBlank(message = "Emergency type is required")
        String emergencyType,
        @NotBlank(message = "Escalation level is required")
        String escalationLevel,
        String notes,
        Double latitude,
        Double longitude
) {
}
