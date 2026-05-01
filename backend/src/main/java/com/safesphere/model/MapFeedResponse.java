package com.safesphere.model;

import java.util.List;

public record MapFeedResponse(
        MapPinResponse userLocation,
        List<MapPinResponse> alertPins,
        List<MapPinResponse> resourcePins,
        List<MapPinResponse> reportPins
) {
}
