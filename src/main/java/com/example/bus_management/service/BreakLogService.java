package com.example.bus_management.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bus_management.exception.ResourceNotFoundException;
import com.example.bus_management.model.BreakLog;
import com.example.bus_management.model.BreakLog.BreakStatus;
import com.example.bus_management.model.User;
import com.example.bus_management.model.Vehicle;
import com.example.bus_management.repository.BreakLogRepository;
import com.example.bus_management.repository.UserRepository;
import com.example.bus_management.repository.VehicleRepository;

/**
 * Service layer for Break Log management operations.
 * 
 * This service provides comprehensive break log management functionality including:
 * - Break log creation and management for drivers
 * - Break log status transitions (OPEN → CLOSED → FLAGGED)
 * - Location tracking for break logs
 * - Business rule enforcement (max duration, validation)
 * - Manager oversight capabilities (view/filter/flag break logs)
 * - Audit logging for all break log actions
 * 
 * Business Rules:
 * - Only DRIVER role can create break logs
 * - Drivers can only create break logs for vehicles they're assigned to
 * - Break logs must have a valid reason and location
 * - Maximum break duration is configurable (default: 4 hours)
 * - Only MANAGER role can flag break logs for review
 * - Break logs cannot be deleted, only status updated
 * - Audit trails are maintained for all operations
 * 
 * All operations are transactional to ensure data consistency.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 3
 */
@Service
@Transactional(readOnly = true)
public class BreakLogService {

    /**
     * Maximum allowed break duration in hours
     */
    private static final int MAX_BREAK_DURATION_HOURS = 4;

    /**
     * Repository for break log data access operations
     */
    @Autowired
    private BreakLogRepository breakLogRepository;

    /**
     * Repository for user data access operations
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * Repository for vehicle data access operations
     */
    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * Service for audit logging operations
     */
    @Autowired
    private AuditLogService auditLogService;

    /**
     * Retrieves all break logs with pagination support.
     * 
     * This method provides paginated access to all break logs in the system.
     * Only managers can access all break logs.
     * 
     * @param pageable Pagination and sorting parameters
     * @return Paginated list of break logs
     */
    public Page<BreakLog> getAllBreakLogs(Pageable pageable) {
        return breakLogRepository.findAll(pageable);
    }

    /**
     * Retrieves a specific break log by ID.
     * 
     * @param id Break log ID to retrieve
     * @return Break log entity
     * @throws ResourceNotFoundException if break log does not exist
     */
    public BreakLog findBreakLogById(Long id) {
        return breakLogRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Break log not found with ID: " + id));
    }

    /**
     * Retrieves all break logs for a specific driver.
     * 
     * Drivers can only view their own break logs.
     * Managers can view break logs for any driver.
     * 
     * @param driverId Driver ID to retrieve break logs for
     * @return List of break logs for the specified driver
     */
    public List<BreakLog> findBreakLogsByDriver(Long driverId) {
        // Validate driver exists
        User driver = userRepository.findById(driverId)
            .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + driverId));

        if (driver.getRole() != User.Role.DRIVER) {
            throw new IllegalArgumentException("User with ID " + driverId + " is not a driver");
        }

        return breakLogRepository.findByDriverId(driverId);
    }

    /**
     * Retrieves all break logs for a specific vehicle.
     * 
     * @param vehicleId Vehicle ID to retrieve break logs for
     * @return List of break logs for the specified vehicle
     */
    public List<BreakLog> findBreakLogsByVehicle(Long vehicleId) {
        // Validate vehicle exists
        vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));

        return breakLogRepository.findByVehicleId(vehicleId);
    }

    /**
     * Retrieves all break logs with a specific status.
     * 
     * This method is primarily used by managers to filter break logs
     * for review and management purposes.
     * 
     * @param status Break status to filter by
     * @return List of break logs with the specified status
     */
    public List<BreakLog> findBreakLogsByStatus(BreakStatus status) {
        return breakLogRepository.findByStatus(status);
    }

    /**
     * Starts a new break log for a driver.
     * 
     * This method creates a new break log entry when a driver begins a break.
     * The break log will have status OPEN and the current timestamp as start time.
     * 
     * Business Rules:
     * - Driver must be assigned to the vehicle
     * - Reason and location are required
     * - Driver cannot have another open break log
     * 
     * @param driverId ID of the driver starting the break
     * @param vehicleId ID of the vehicle being taken on break
     * @param reason Reason for the break (mandatory)
     * @param locationLat Latitude of break location
     * @param locationLng Longitude of break location
     * @return Created break log entity
     * @throws IllegalArgumentException if validation fails
     * @throws IllegalStateException if driver has an open break log
     */
    @Transactional
    public BreakLog startBreak(Long driverId, Long vehicleId, String reason, 
                              BigDecimal locationLat, BigDecimal locationLng) {
        
        // Validate driver exists and is a driver
        User driver = userRepository.findById(driverId)
            .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + driverId));

        if (driver.getRole() != User.Role.DRIVER) {
            throw new IllegalArgumentException("User with ID " + driverId + " is not a driver");
        }

        // Validate vehicle exists
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));

        // Validate driver is assigned to the vehicle
        if (vehicle.getPrimaryDriver() == null || !vehicle.getPrimaryDriver().getId().equals(driverId)) {
            throw new IllegalArgumentException("Driver is not assigned to vehicle with ID: " + vehicleId);
        }

        // Validate required fields
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Break reason is required");
        }

        if (locationLat == null || locationLng == null) {
            throw new IllegalArgumentException("Break location coordinates are required");
        }

        // Check if driver has any open break logs
        List<BreakLog> openBreakLogs = breakLogRepository.findByDriverIdAndStatus(driverId, BreakStatus.OPEN);
        if (!openBreakLogs.isEmpty()) {
            throw new IllegalStateException("Driver already has an open break log. End the current break before starting a new one.");
        }

        // Create new break log
        BreakLog breakLog = new BreakLog();
        breakLog.setDriver(driver);
        breakLog.setVehicle(vehicle);
        breakLog.setReason(reason.trim());
        breakLog.setLocationLat(locationLat);
        breakLog.setLocationLng(locationLng);
        breakLog.setStatus(BreakStatus.OPEN);
        // startTime and createdAt will be set by @PrePersist

        BreakLog savedBreakLog = breakLogRepository.save(breakLog);

        // Log the action
        auditLogService.logAction(
            "START_BREAK",
            "BreakLog",
            savedBreakLog.getId(),
            Map.of(
                "driverId", driverId,
                "driverName", driver.getFullName() != null ? driver.getFullName() : driver.getEmail(),
                "vehicleId", vehicleId,
                "vehiclePlateNumber", vehicle.getPlateNumber(),
                "reason", reason,
                "location", Map.of(
                    "lat", locationLat,
                    "lng", locationLng
                )
            )
        );

        return savedBreakLog;
    }

    /**
     * Ends an active break log for a driver.
     * 
     * This method updates an existing open break log to closed status
     * and sets the end time to the current timestamp.
     * 
     * Business Rules:
     * - Break log must exist and be in OPEN status
     * - Only the driver who started the break can end it
     * - Maximum break duration is enforced
     * 
     * @param breakLogId ID of the break log to end
     * @param driverId ID of the driver ending the break
     * @return Updated break log entity
     * @throws ResourceNotFoundException if break log does not exist
     * @throws IllegalStateException if break log is not open or exceeds max duration
     */
    @Transactional
    public BreakLog endBreak(Long breakLogId, Long driverId) {
        // Find and validate break log
        BreakLog breakLog = findBreakLogById(breakLogId);

        // Validate driver ownership
        if (!breakLog.getDriver().getId().equals(driverId)) {
            throw new IllegalArgumentException("Driver can only end their own break logs");
        }

        // Validate break log status
        if (breakLog.getStatus() != BreakStatus.OPEN) {
            throw new IllegalStateException("Break log is not open. Current status: " + breakLog.getStatus());
        }

        // Set end time and validate duration
        LocalDateTime endTime = LocalDateTime.now();
        Duration breakDuration = Duration.between(breakLog.getStartTime(), endTime);
        
        if (breakDuration.toHours() > MAX_BREAK_DURATION_HOURS) {
            // Automatically flag for review if exceeding maximum duration
            breakLog.setStatus(BreakStatus.FLAGGED);
            
            // Log flagging action
            auditLogService.logAction(
                "AUTO_FLAG_BREAK",
                "BreakLog",
                breakLogId,
                Map.of(
                    "reason", "Exceeded maximum break duration",
                    "maxDurationHours", MAX_BREAK_DURATION_HOURS,
                    "actualDurationHours", breakDuration.toHours(),
                    "driverId", driverId
                )
            );
        } else {
            breakLog.setStatus(BreakStatus.CLOSED);
        }

        breakLog.setEndTime(endTime);
        BreakLog savedBreakLog = breakLogRepository.save(breakLog);

        // Log the action
        auditLogService.logAction(
            "END_BREAK",
            "BreakLog",
            breakLogId,
            Map.of(
                "driverId", driverId,
                "driverName", breakLog.getDriver().getFullName() != null ? 
                    breakLog.getDriver().getFullName() : breakLog.getDriver().getEmail(),
                "vehicleId", breakLog.getVehicle().getId(),
                "vehiclePlateNumber", breakLog.getVehicle().getPlateNumber(),
                "durationMinutes", breakDuration.toMinutes(),
                "finalStatus", breakLog.getStatus().toString()
            )
        );

        return savedBreakLog;
    }

    /**
     * Flags a break log for manager review.
     * 
     * This method allows managers to flag break logs that require
     * additional review or investigation.
     * 
     * Only managers can flag break logs.
     * 
     * @param breakLogId ID of the break log to flag
     * @param reason Reason for flagging (optional)
     * @return Updated break log entity
     * @throws ResourceNotFoundException if break log does not exist
     * @throws IllegalStateException if break log is already flagged
     */
    @Transactional
    public BreakLog flagBreakLog(Long breakLogId, String reason) {
        BreakLog breakLog = findBreakLogById(breakLogId);

        if (breakLog.getStatus() == BreakStatus.FLAGGED) {
            throw new IllegalStateException("Break log is already flagged for review");
        }

        breakLog.setStatus(BreakStatus.FLAGGED);
        BreakLog savedBreakLog = breakLogRepository.save(breakLog);

        // Log the action
        auditLogService.logAction(
            "FLAG_BREAK",
            "BreakLog",
            breakLogId,
            Map.of(
                "previousStatus", breakLog.getStatus().toString(),
                "flagReason", reason != null ? reason : "Manual flag by manager",
                "driverId", breakLog.getDriver().getId(),
                "vehicleId", breakLog.getVehicle().getId()
            )
        );

        return savedBreakLog;
    }

    /**
     * Clears the flag from a break log.
     * 
     * This method allows managers to clear flags from break logs
     * after review is complete.
     * 
     * Only managers can clear flags.
     * 
     * @param breakLogId ID of the break log to unflag
     * @return Updated break log entity
     * @throws ResourceNotFoundException if break log does not exist
     * @throws IllegalStateException if break log is not flagged
     */
    @Transactional
    public BreakLog unflagBreakLog(Long breakLogId) {
        BreakLog breakLog = findBreakLogById(breakLogId);

        if (breakLog.getStatus() != BreakStatus.FLAGGED) {
            throw new IllegalStateException("Break log is not flagged. Current status: " + breakLog.getStatus());
        }

        // Set status back to CLOSED since the break should be ended by now
        breakLog.setStatus(BreakStatus.CLOSED);
        BreakLog savedBreakLog = breakLogRepository.save(breakLog);

        // Log the action
        auditLogService.logAction(
            "UNFLAG_BREAK",
            "BreakLog",
            breakLogId,
            Map.of(
                "newStatus", "CLOSED",
                "driverId", breakLog.getDriver().getId(),
                "vehicleId", breakLog.getVehicle().getId()
            )
        );

        return savedBreakLog;
    }

    /**
     * Searches for break logs by date range.
     * 
     * This method provides filtering capabilities for managers
     * to review break logs within specific time periods.
     * 
     * @param startDate Start date for search range
     * @param endDate End date for search range
     * @return List of break logs within the date range
     */
    public List<BreakLog> findBreakLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        return breakLogRepository.findByStartTimeBetween(startDate, endDate);
    }

    /**
     * Gets summary statistics for break logs.
     * 
     * This method provides aggregate information about break logs
     * for management reporting purposes.
     * 
     * @return Map containing break log statistics
     */
    public Map<String, Object> getBreakLogStatistics() {
        long totalBreakLogs = breakLogRepository.count();
        long openBreakLogs = breakLogRepository.findByStatus(BreakStatus.OPEN).size();
        long flaggedBreakLogs = breakLogRepository.findByStatus(BreakStatus.FLAGGED).size();
        long closedBreakLogs = breakLogRepository.findByStatus(BreakStatus.CLOSED).size();

        return Map.of(
            "totalBreakLogs", totalBreakLogs,
            "openBreakLogs", openBreakLogs,
            "flaggedBreakLogs", flaggedBreakLogs,
            "closedBreakLogs", closedBreakLogs,
            "flaggedPercentage", totalBreakLogs > 0 ? (flaggedBreakLogs * 100.0 / totalBreakLogs) : 0.0
        );
    }
}
