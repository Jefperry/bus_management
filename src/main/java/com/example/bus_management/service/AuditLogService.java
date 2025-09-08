package com.example.bus_management.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bus_management.model.AuditLog;
import com.example.bus_management.model.User;
import com.example.bus_management.repository.AuditLogRepository;
import com.example.bus_management.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Service for managing audit logs in the Public Fleet Transport Management System.
 * 
 * This service provides comprehensive audit logging functionality for tracking:
 * - User actions across the system
 * - CRUD operations on critical entities (Vehicle, Route, User)
 * - Security-related events
 * - Administrative actions
 * 
 * Audit logs are essential for:
 * - Compliance and regulatory requirements
 * - Security monitoring and incident response
 * - Change tracking and accountability
 * - System troubleshooting and forensics
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 2
 */
@Service
@Transactional
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public AuditLogService(AuditLogRepository auditLogRepository, 
                          UserRepository userRepository,
                          ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Logs a user action for audit purposes.
     * 
     * This method captures essential information about user actions including:
     * - Who performed the action (actor)
     * - What action was performed
     * - When the action occurred
     * - What entity was affected
     * - Additional metadata in JSON format
     * 
     * @param action The action performed (e.g., "CREATE", "UPDATE", "DELETE")
     * @param entityType The type of entity affected (e.g., "Vehicle", "Route")
     * @param entityId The ID of the affected entity
     * @param metadata Additional context data (will be serialized to JSON)
     */
    public void logAction(String action, String entityType, Long entityId, Object metadata) {
        try {
            AuditLog auditLog = new AuditLog();
            
            // Set actor (current authenticated user)
            Long actorUserId = getCurrentUserId();
            auditLog.setActorUserId(actorUserId);
            
            // Set action details
            auditLog.setAction(action);
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId);
            
            // Serialize metadata to JSON
            if (metadata != null) {
                String metaJson = objectMapper.writeValueAsString(metadata);
                auditLog.setMetaJson(metaJson);
            }
            
            // Save audit log
            auditLogRepository.save(auditLog);
            
        } catch (JsonProcessingException e) {
            // Log error but don't fail the main operation
            System.err.println("Failed to serialize audit metadata: " + e.getMessage());
        } catch (Exception e) {
            // Log error but don't fail the main operation
            System.err.println("Failed to create audit log: " + e.getMessage());
        }
    }

    /**
     * Logs a vehicle-related action.
     * 
     * @param action The action performed (CREATE, UPDATE, DELETE, ASSIGN_DRIVER, etc.)
     * @param vehicleId The ID of the vehicle
     * @param metadata Additional context data
     */
    public void logVehicleAction(String action, Long vehicleId, Object metadata) {
        logAction(action, "Vehicle", vehicleId, metadata);
    }

    /**
     * Logs a route-related action.
     * 
     * @param action The action performed (CREATE, UPDATE, DELETE)
     * @param routeId The ID of the route
     * @param metadata Additional context data
     */
    public void logRouteAction(String action, Long routeId, Object metadata) {
        logAction(action, "Route", routeId, metadata);
    }

    /**
     * Logs a user-related action.
     * 
     * @param action The action performed (CREATE, UPDATE, DELETE, LOGIN, etc.)
     * @param userId The ID of the user
     * @param metadata Additional context data
     */
    public void logUserAction(String action, Long userId, Object metadata) {
        logAction(action, "User", userId, metadata);
    }

    /**
     * Gets the current authenticated user's ID.
     * 
     * @return Current user ID or null if not authenticated
     */
    private Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                String email = authentication.getName();
                if (email != null && !email.equals("anonymousUser")) {
                    User user = userRepository.findByEmail(email).orElse(null);
                    return user != null ? user.getId() : null;
                }
            }
        } catch (Exception e) {
            // Return null if unable to determine current user
        }
        return null;
    }

    /**
     * Creates audit metadata object for entity changes.
     * 
     * @param oldValue The previous value (for updates)
     * @param newValue The new value
     * @return Metadata object containing change information
     */
    public AuditMetadata createChangeMetadata(Object oldValue, Object newValue) {
        return new AuditMetadata(oldValue, newValue);
    }

    /**
     * Simple metadata class for audit log context.
     */
    public static class AuditMetadata {
        private Object oldValue;
        private Object newValue;
        private LocalDateTime timestamp;

        public AuditMetadata(Object oldValue, Object newValue) {
            this.oldValue = oldValue;
            this.newValue = newValue;
            this.timestamp = LocalDateTime.now();
        }

        // Getters and Setters
        public Object getOldValue() { return oldValue; }
        public void setOldValue(Object oldValue) { this.oldValue = oldValue; }
        
        public Object getNewValue() { return newValue; }
        public void setNewValue(Object newValue) { this.newValue = newValue; }
        
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
}
