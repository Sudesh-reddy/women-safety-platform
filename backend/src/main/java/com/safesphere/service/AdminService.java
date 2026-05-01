package com.safesphere.service;

import com.safesphere.model.AdminOverviewResponse;
import com.safesphere.model.IncidentReport;
import com.safesphere.model.SafetyAlert;
import com.safesphere.repository.AppUserRepository;
import com.safesphere.repository.IncidentReportRepository;
import com.safesphere.repository.ResourceCenterRepository;
import com.safesphere.repository.SafetyAlertRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminService {

    private final AppUserRepository appUserRepository;
    private final SafetyAlertRepository safetyAlertRepository;
    private final IncidentReportRepository incidentReportRepository;
    private final ResourceCenterRepository resourceCenterRepository;
    private final PlatformService platformService;

    public AdminService(
            AppUserRepository appUserRepository,
            SafetyAlertRepository safetyAlertRepository,
            IncidentReportRepository incidentReportRepository,
            ResourceCenterRepository resourceCenterRepository,
            PlatformService platformService
    ) {
        this.appUserRepository = appUserRepository;
        this.safetyAlertRepository = safetyAlertRepository;
        this.incidentReportRepository = incidentReportRepository;
        this.resourceCenterRepository = resourceCenterRepository;
        this.platformService = platformService;
    }

    public AdminOverviewResponse getOverview() {
        long activeAlerts = safetyAlertRepository.findAll().stream()
                .filter(alert -> !alert.getStatus().equalsIgnoreCase("Resolved"))
                .count();

        long pendingReports = incidentReportRepository.findAll().stream()
                .filter(report -> report.getStatus().toLowerCase().contains("pending"))
                .count();

        long verifiedResources = resourceCenterRepository.findAll().stream()
                .filter(resource -> resource.isVerified())
                .count();

        return new AdminOverviewResponse(
                appUserRepository.count(),
                activeAlerts,
                pendingReports,
                verifiedResources,
                appUserRepository.findAll().stream()
                        .sorted((left, right) -> right.getCreatedAt().compareTo(left.getCreatedAt()))
                        .limit(5)
                        .map(platformService::toProfile)
                        .toList(),
                safetyAlertRepository.findTop10ByOrderByCreatedAtDesc(),
                incidentReportRepository.findTop10ByOrderByCreatedAtDesc()
        );
    }

    public SafetyAlert updateAlertStatus(Long id, String status) {
        SafetyAlert alert = safetyAlertRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found."));

        alert.setStatus(status);
        return safetyAlertRepository.save(alert);
    }

    public IncidentReport updateReportStatus(Long id, String status) {
        IncidentReport report = incidentReportRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found."));

        report.setStatus(status);
        return incidentReportRepository.save(report);
    }
}
