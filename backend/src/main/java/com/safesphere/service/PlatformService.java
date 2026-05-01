package com.safesphere.service;

import com.safesphere.model.AppUser;
import com.safesphere.model.DashboardResponse;
import com.safesphere.model.IncidentReport;
import com.safesphere.model.IncidentReportRequest;
import com.safesphere.model.LocationUpdateRequest;
import com.safesphere.model.MapFeedResponse;
import com.safesphere.model.MapPinResponse;
import com.safesphere.model.SafetyAlert;
import com.safesphere.model.SafetyAlertRequest;
import com.safesphere.model.UserProfileResponse;
import com.safesphere.repository.AppUserRepository;
import com.safesphere.repository.CommunityGroupRepository;
import com.safesphere.repository.EmergencyContactRepository;
import com.safesphere.repository.IncidentReportRepository;
import com.safesphere.repository.ResourceCenterRepository;
import com.safesphere.repository.SafetyAlertRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class PlatformService {

    private final AppUserRepository appUserRepository;
    private final EmergencyContactRepository emergencyContactRepository;
    private final ResourceCenterRepository resourceCenterRepository;
    private final CommunityGroupRepository communityGroupRepository;
    private final SafetyAlertRepository safetyAlertRepository;
    private final IncidentReportRepository incidentReportRepository;

    public PlatformService(
            AppUserRepository appUserRepository,
            EmergencyContactRepository emergencyContactRepository,
            ResourceCenterRepository resourceCenterRepository,
            CommunityGroupRepository communityGroupRepository,
            SafetyAlertRepository safetyAlertRepository,
            IncidentReportRepository incidentReportRepository
    ) {
        this.appUserRepository = appUserRepository;
        this.emergencyContactRepository = emergencyContactRepository;
        this.resourceCenterRepository = resourceCenterRepository;
        this.communityGroupRepository = communityGroupRepository;
        this.safetyAlertRepository = safetyAlertRepository;
        this.incidentReportRepository = incidentReportRepository;
    }

    public DashboardResponse getDashboard(AppUser user) {
        return new DashboardResponse(
                toProfile(user),
                emergencyContactRepository.findByUserIdOrderByPriorityOrderAsc(user.getId()),
                resourceCenterRepository.findAll(),
                communityGroupRepository.findAll(),
                safetyAlertRepository.findTop10ByOrderByCreatedAtDesc(),
                incidentReportRepository.findTop10ByOrderByCreatedAtDesc()
        );
    }

    public SafetyAlert createAlert(AppUser user, SafetyAlertRequest request) {
        SafetyAlert alert = new SafetyAlert(
                user.getFullName(),
                request.location(),
                request.emergencyType(),
                request.escalationLevel(),
                request.notes(),
                "Escalated to support circle",
                pickLatitude(user, request.latitude()),
                pickLongitude(user, request.longitude()),
                LocalDateTime.now(),
                user
        );

        return safetyAlertRepository.save(alert);
    }

    public IncidentReport createReport(AppUser user, IncidentReportRequest request) {
        IncidentReport report = new IncidentReport(
                request.title(),
                request.area(),
                request.category(),
                request.severity(),
                request.description(),
                "Submitted for moderation",
                pickLatitude(user, request.latitude()),
                pickLongitude(user, request.longitude()),
                LocalDateTime.now(),
                user
        );

        return incidentReportRepository.save(report);
    }

    public UserProfileResponse updateLocation(AppUser user, LocationUpdateRequest request) {
        user.setLatitude(request.latitude());
        user.setLongitude(request.longitude());

        if (request.label() != null && !request.label().isBlank()) {
            user.setHomeZone(request.label());
        }

        AppUser updated = appUserRepository.save(user);
        return toProfile(updated);
    }

    public MapFeedResponse getMapFeed(AppUser user) {
        MapPinResponse userPin = user.getLatitude() == null || user.getLongitude() == null
                ? null
                : new MapPinResponse(
                        user.getId(),
                        user.getFullName(),
                        "Live location shared with trusted support",
                        user.getLatitude(),
                        user.getLongitude(),
                        "user"
                );

        List<MapPinResponse> alertPins = safetyAlertRepository.findAll().stream()
                .filter(alert -> alert.getLatitude() != null && alert.getLongitude() != null)
                .sorted(Comparator.comparing(SafetyAlert::getCreatedAt).reversed())
                .limit(10)
                .map(alert -> new MapPinResponse(
                        alert.getId(),
                        alert.getEmergencyType(),
                        alert.getLocation() + " - " + alert.getStatus(),
                        alert.getLatitude(),
                        alert.getLongitude(),
                        "alert"
                ))
                .toList();

        List<MapPinResponse> resourcePins = resourceCenterRepository.findAll().stream()
                .filter(resource -> resource.getLatitude() != null && resource.getLongitude() != null)
                .map(resource -> new MapPinResponse(
                        resource.getId(),
                        resource.getName(),
                        resource.getType() + " - " + resource.getAvailability(),
                        resource.getLatitude(),
                        resource.getLongitude(),
                        "resource"
                ))
                .toList();

        List<MapPinResponse> reportPins = incidentReportRepository.findAll().stream()
                .filter(report -> report.getLatitude() != null && report.getLongitude() != null)
                .sorted(Comparator.comparing(IncidentReport::getCreatedAt).reversed())
                .limit(10)
                .map(report -> new MapPinResponse(
                        report.getId(),
                        report.getTitle(),
                        report.getArea() + " - " + report.getStatus(),
                        report.getLatitude(),
                        report.getLongitude(),
                        "report"
                ))
                .toList();

        return new MapFeedResponse(userPin, alertPins, resourcePins, reportPins);
    }

    public UserProfileResponse toProfile(AppUser user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                user.getGuardianPhone(),
                user.getHomeZone(),
                user.getLatitude(),
                user.getLongitude()
        );
    }

    private Double pickLatitude(AppUser user, Double latitude) {
        return latitude != null ? latitude : user.getLatitude();
    }

    private Double pickLongitude(AppUser user, Double longitude) {
        return longitude != null ? longitude : user.getLongitude();
    }
}
