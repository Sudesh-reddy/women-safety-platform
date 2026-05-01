package com.safesphere.config;

import com.safesphere.model.AppUser;
import com.safesphere.model.CommunityGroup;
import com.safesphere.model.EmergencyContact;
import com.safesphere.model.IncidentReport;
import com.safesphere.model.ResourceCenter;
import com.safesphere.model.SafetyAlert;
import com.safesphere.model.UserRole;
import com.safesphere.repository.AppUserRepository;
import com.safesphere.repository.CommunityGroupRepository;
import com.safesphere.repository.EmergencyContactRepository;
import com.safesphere.repository.IncidentReportRepository;
import com.safesphere.repository.ResourceCenterRepository;
import com.safesphere.repository.SafetyAlertRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedPlatform(
            AppUserRepository appUserRepository,
            EmergencyContactRepository emergencyContactRepository,
            ResourceCenterRepository resourceCenterRepository,
            CommunityGroupRepository communityGroupRepository,
            SafetyAlertRepository safetyAlertRepository,
            IncidentReportRepository incidentReportRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (appUserRepository.count() > 0) {
                return;
            }

            AppUser user = appUserRepository.save(new AppUser(
                    "Meera Krishnan",
                    "meera@safesphere.com",
                    passwordEncoder.encode("user123"),
                    UserRole.USER,
                    "+91 98765 00001",
                    "Velachery, Chennai",
                    12.9756,
                    80.2209,
                    LocalDateTime.now().minusDays(5)
            ));

            AppUser admin = appUserRepository.save(new AppUser(
                    "Admin Priya",
                    "admin@safesphere.com",
                    passwordEncoder.encode("admin123"),
                    UserRole.ADMIN,
                    "+91 98765 00002",
                    "Command Center",
                    13.0827,
                    80.2707,
                    LocalDateTime.now().minusDays(8)
            ));

            emergencyContactRepository.save(new EmergencyContact("Ananya Rao", "Sister", "+91 98765 11111", 1, user));
            emergencyContactRepository.save(new EmergencyContact("Inspector Meera", "Police Desk", "112", 2, user));
            emergencyContactRepository.save(new EmergencyContact("Campus Ally Team", "Volunteer Circle", "+91 98765 22222", 3, user));

            resourceCenterRepository.save(new ResourceCenter("Women Helpline", "Emergency Helpline", "National Support Line", "24/7", 13.0827, 80.2707, true));
            resourceCenterRepository.save(new ResourceCenter("Sakhi Support Center", "Counseling", "Anna Nagar, Chennai", "9 AM - 8 PM", 13.0848, 80.2100, true));
            resourceCenterRepository.save(new ResourceCenter("Legal Aid Collective", "Legal Assistance", "T Nagar, Chennai", "Weekdays", 13.0405, 80.2337, true));

            communityGroupRepository.save(new CommunityGroup("Night Walk Buddies", "Safe commute coordination", 124, "South Chennai", "Phoenix Mall Hub", true));
            communityGroupRepository.save(new CommunityGroup("Campus Equality Forum", "Student support and awareness", 88, "Guindy", "University square", true));
            communityGroupRepository.save(new CommunityGroup("Neighborhood Response Circle", "Local volunteer check-ins", 46, "Adyar", "Community hall", true));

            safetyAlertRepository.save(new SafetyAlert(
                    user.getFullName(),
                    "Velachery Bus Stop",
                    "Unsafe transport",
                    "High",
                    "Driver route mismatch reported",
                    "Responders notified",
                    12.9758,
                    80.2211,
                    LocalDateTime.now().minusMinutes(25),
                    user
            ));

            safetyAlertRepository.save(new SafetyAlert(
                    admin.getFullName(),
                    "Guindy Flyover",
                    "Need escort",
                    "Moderate",
                    "Volunteer team requested for late-night commute",
                    "Volunteer assigned",
                    13.0105,
                    80.2123,
                    LocalDateTime.now().minusHours(2),
                    admin
            ));

            incidentReportRepository.save(new IncidentReport(
                    "Poor lighting near metro exit",
                    "Guindy Station",
                    "Poor lighting",
                    "Medium",
                    "Street lights are out near the exit road after 8 PM.",
                    "Pending review",
                    13.0102,
                    80.2116,
                    LocalDateTime.now().minusHours(4),
                    user
            ));

            incidentReportRepository.save(new IncidentReport(
                    "Repeated harassment complaints",
                    "T Nagar Main Road",
                    "Harassment",
                    "High",
                    "Several commuters reported verbal harassment around the bus shelter.",
                    "Escalated",
                    13.0412,
                    80.2331,
                    LocalDateTime.now().minusHours(8),
                    user
            ));
        };
    }
}
