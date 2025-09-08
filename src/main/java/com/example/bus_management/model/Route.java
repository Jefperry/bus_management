package com.example.bus_management.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a bus route in the Public Fleet Transport Management System.
 * Routes have a unique code, name, and service hours.
 */
@Entity
@Table(name = "routes")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 16, nullable = false, unique = true)
    private String code;

    @Column(length = 120, nullable = false)
    private String name;

    /**
     * Service hours stored as JSON string: { "start": "05:00", "end": "23:00" }
     * This represents the hours during which the route is serviced.
     */
    @Column(name = "service_hours", columnDefinition = "json")
    private String serviceHours;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Pre-persist hook to set createdAt timestamp before entity is saved
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * Pre-update hook to set updatedAt timestamp whenever entity is updated
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getServiceHours() {
        return serviceHours;
    }

    public void setServiceHours(String serviceHours) {
        this.serviceHours = serviceHours;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
