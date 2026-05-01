package com.safesphere.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class SafetyAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String requesterName;
    private String location;
    private String emergencyType;
    private String escalationLevel;
    private String notes;
    private String status;
    private Double latitude;
    private Double longitude;
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    public SafetyAlert() {
    }

    public SafetyAlert(String requesterName, String location, String emergencyType, String escalationLevel, String notes, String status, Double latitude, Double longitude, LocalDateTime createdAt, AppUser user) {
        this.requesterName = requesterName;
        this.location = location;
        this.emergencyType = emergencyType;
        this.escalationLevel = escalationLevel;
        this.notes = notes;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
        this.createdAt = createdAt;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getLocation() {
        return location;
    }

    public String getEmergencyType() {
        return emergencyType;
    }

    public String getEscalationLevel() {
        return escalationLevel;
    }

    public String getNotes() {
        return notes;
    }

    public String getStatus() {
        return status;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @JsonIgnore
    public AppUser getUser() {
        return user;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
