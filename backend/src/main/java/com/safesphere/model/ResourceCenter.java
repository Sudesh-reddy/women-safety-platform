package com.safesphere.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ResourceCenter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String type;
    private String address;
    private String availability;
    private Double latitude;
    private Double longitude;
    private boolean verified;

    public ResourceCenter() {
    }

    public ResourceCenter(String name, String type, String address, String availability, Double latitude, Double longitude, boolean verified) {
        this.name = name;
        this.type = type;
        this.address = address;
        this.availability = availability;
        this.latitude = latitude;
        this.longitude = longitude;
        this.verified = verified;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getAddress() {
        return address;
    }

    public String getAvailability() {
        return availability;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public boolean isVerified() {
        return verified;
    }
}
