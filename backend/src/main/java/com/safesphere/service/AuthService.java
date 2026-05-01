package com.safesphere.service;

import com.safesphere.model.AppUser;
import com.safesphere.model.AuthLoginRequest;
import com.safesphere.model.AuthRegisterRequest;
import com.safesphere.model.AuthResponse;
import com.safesphere.model.UserRole;
import com.safesphere.model.UserSession;
import com.safesphere.repository.AppUserRepository;
import com.safesphere.repository.UserSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final UserSessionRepository userSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final PlatformService platformService;

    public AuthService(
            AppUserRepository appUserRepository,
            UserSessionRepository userSessionRepository,
            PasswordEncoder passwordEncoder,
            PlatformService platformService
    ) {
        this.appUserRepository = appUserRepository;
        this.userSessionRepository = userSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.platformService = platformService;
    }

    public AuthResponse register(AuthRegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        appUserRepository.findByEmailIgnoreCase(normalizedEmail)
                .ifPresent(user -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered.");
                });

        AppUser user = appUserRepository.save(new AppUser(
                request.fullName(),
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                UserRole.USER,
                request.guardianPhone(),
                request.homeZone(),
                null,
                null,
                LocalDateTime.now()
        ));

        return buildResponse(user);
    }

    public AuthResponse login(AuthLoginRequest request) {
        AppUser user = appUserRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        return buildResponse(user);
    }

    public AppUser requireUser(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing auth token.");
        }

        UserSession session = userSessionRepository.findByTokenAndActiveTrue(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session not found."));

        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            session.setActive(false);
            userSessionRepository.save(session);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired.");
        }

        return session.getUser();
    }

    public AppUser requireAdmin(String token) {
        AppUser user = requireUser(token);

        if (user.getRole() != UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required.");
        }

        return user;
    }

    private AuthResponse buildResponse(AppUser user) {
        String token = UUID.randomUUID().toString();
        userSessionRepository.save(new UserSession(
                token,
                LocalDateTime.now().plusDays(7),
                true,
                user
        ));

        return new AuthResponse(token, platformService.toProfile(user));
    }
}
