package com.safesphere.model;

import jakarta.validation.constraints.NotBlank;

public record IncidentReportRequest(
        @NotBlank(message = "Title is required")
        String title,
        @NotBlank(message = "Area is required")
        String area,
        @NotBlank(message = "Category is required")
        String category,
        @NotBlank(message = "Severity is required")
        String severity,
        @NotBlank(message = "Description is required")
        String description,
        Double latitude,
        Double longitude
) {
}
