package com.safesphere.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class CommunityGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String focus;
    private int members;
    private String region;
    private String meetingPoint;
    private boolean verified;

    public CommunityGroup() {
    }

    public CommunityGroup(String name, String focus, int members, String region, String meetingPoint, boolean verified) {
        this.name = name;
        this.focus = focus;
        this.members = members;
        this.region = region;
        this.meetingPoint = meetingPoint;
        this.verified = verified;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getFocus() {
        return focus;
    }

    public int getMembers() {
        return members;
    }

    public String getRegion() {
        return region;
    }

    public String getMeetingPoint() {
        return meetingPoint;
    }

    public boolean isVerified() {
        return verified;
    }
}
