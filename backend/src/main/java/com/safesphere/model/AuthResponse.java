package com.safesphere.model;

public record AuthResponse(
        String token,
        UserProfileResponse user
) {
}
