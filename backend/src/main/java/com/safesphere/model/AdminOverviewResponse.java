package com.safesphere.model;

import java.util.List;

public record AdminOverviewResponse(
        long totalUsers,
        long activeAlerts,
        long pendingReports,
        long verifiedResources,
        List<UserProfileResponse> recentUsers,
        List<SafetyAlert> latestAlerts,
        List<IncidentReport> latestReports
) {
}
