package com.safesphere.model;

import java.util.List;

public record DashboardResponse(
        UserProfileResponse currentUser,
        List<EmergencyContact> contacts,
        List<ResourceCenter> resources,
        List<CommunityGroup> groups,
        List<SafetyAlert> alerts,
        List<IncidentReport> reports
) {
}
