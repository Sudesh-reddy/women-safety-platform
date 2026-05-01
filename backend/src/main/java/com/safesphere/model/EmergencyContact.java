package com.safesphere.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class EmergencyContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String relationship;
    private String phone;
    private Integer priorityOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    public EmergencyContact() {
    }

    public EmergencyContact(String name, String relationship, String phone, Integer priorityOrder, AppUser user) {
        this.name = name;
        this.relationship = relationship;
        this.phone = phone;
        this.priorityOrder = priorityOrder;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRelationship() {
        return relationship;
    }

    public String getPhone() {
        return phone;
    }

    public Integer getPriorityOrder() {
        return priorityOrder;
    }

    @JsonIgnore
    public AppUser getUser() {
        return user;
    }
}
