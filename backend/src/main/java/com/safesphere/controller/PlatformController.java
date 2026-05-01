package com.safesphere.controller;

import com.safesphere.model.DashboardResponse;
import com.safesphere.model.IncidentReport;
import com.safesphere.model.IncidentReportRequest;
import com.safesphere.model.LocationUpdateRequest;
import com.safesphere.model.MapFeedResponse;
import com.safesphere.model.SafetyAlert;
import com.safesphere.model.SafetyAlertRequest;
import com.safesphere.model.UserProfileResponse;
import com.safesphere.service.AuthService;
import com.safesphere.service.PlatformService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PlatformController {

    private final PlatformService platformService;
    private final AuthService authService;

    public PlatformController(PlatformService platformService, AuthService authService) {
        this.platformService = platformService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard(@RequestHeader("X-Auth-Token") String token) {
        return platformService.getDashboard(authService.requireUser(token));
    }

    @GetMapping("/map")
    public MapFeedResponse getMap(@RequestHeader("X-Auth-Token") String token) {
        return platformService.getMapFeed(authService.requireUser(token));
    }

    @PostMapping("/alerts")
    @ResponseStatus(HttpStatus.CREATED)
    public SafetyAlert createAlert(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody SafetyAlertRequest request
    ) {
        return platformService.createAlert(authService.requireUser(token), request);
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentReport createReport(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody IncidentReportRequest request
    ) {
        return platformService.createReport(authService.requireUser(token), request);
    }

    @PostMapping("/location")
    public UserProfileResponse updateLocation(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody LocationUpdateRequest request
    ) {
        return platformService.updateLocation(authService.requireUser(token), request);
    }
}
