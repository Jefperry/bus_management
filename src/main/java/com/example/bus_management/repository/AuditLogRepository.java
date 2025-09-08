package com.example.bus_management.repository;

import com.example.bus_management.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for AuditLog entity operations
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    /**
     * Find all audit logs by the actor user ID
     * 
     * @param actorUserId the ID of the user who performed the action
     * @return a list of audit logs for the specified actor
     */
    List<AuditLog> findByActorUserId(Long actorUserId);
    
    /**
     * Find all audit logs for a specific entity type
     * 
     * @param entityType the type of entity
     * @return a list of audit logs for the specified entity type
     */
    List<AuditLog> findByEntityType(String entityType);
    
    /**
     * Find all audit logs for a specific entity
     * 
     * @param entityType the type of entity
     * @param entityId the ID of the entity
     * @return a list of audit logs for the specified entity
     */
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);
    
    /**
     * Find all audit logs within a time range
     * 
     * @param startFrom the starting datetime to filter from
     * @param endTo the ending datetime to filter to
     * @return a list of audit logs within the specified time range
     */
    List<AuditLog> findByCreatedAtBetween(LocalDateTime startFrom, LocalDateTime endTo);
}
