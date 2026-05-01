package com.safesphere.controller;

import com.safesphere.model.AdminOverviewResponse;
import com.safesphere.model.IncidentReport;
import com.safesphere.model.SafetyAlert;
import com.safesphere.model.StatusUpdateRequest;
import com.safesphere.service.AdminService;
import com.safesphere.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AuthService authService;

    public AdminController(AdminService adminService, AuthService authService) {
        this.adminService = adminService;
        this.authService = authService;
    }

    @GetMapping("/overview")
    public AdminOverviewResponse getOverview(@RequestHeader("X-Auth-Token") String token) {
        authService.requireAdmin(token);
        return adminService.getOverview();
    }

    @PutMapping("/alerts/{id}/status")
    public SafetyAlert updateAlertStatus(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        authService.requireAdmin(token);
        return adminService.updateAlertStatus(id, request.status());
    }

    @PutMapping("/reports/{id}/status")
    public IncidentReport updateReportStatus(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        authService.requireAdmin(token);
        return adminService.updateReportStatus(id, request.status());
    }
}
