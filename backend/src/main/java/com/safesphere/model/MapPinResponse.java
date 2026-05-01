package com.safesphere.model;

public record MapPinResponse(
        Long id,
        String label,
        String details,
        Double latitude,
        Double longitude,
        String tone
) {
}
