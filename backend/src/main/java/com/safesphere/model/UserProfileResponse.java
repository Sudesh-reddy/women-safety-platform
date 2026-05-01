package com.safesphere.model;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        String role,
        String guardianPhone,
        String homeZone,
        Double latitude,
        Double longitude
) {
}
