package com.example.bus_management.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.bus_management.model.BreakLog;
import com.example.bus_management.model.BreakLog.BreakStatus;
import com.example.bus_management.service.BreakLogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * REST Controller for Break Log management operations.
 * 
 * This controller provides comprehensive break log management functionality including:
 * - Driver endpoints for starting and ending break logs
 * - Manager endpoints for viewing, filtering, and flagging break logs
 * - Break log status management and business rule enforcement
 * - Location tracking and validation
 * - Audit trail maintenance for all operations
 * 
 * Security:
 * - DRIVER role: Can create and manage their own break logs
 * - MANAGER role: Full access to all break log operations
 * - All endpoints require authentication
 * - Role-based access control enforced via @PreAuthorize
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 3
 */
@RestController
@RequestMapping("/api/break-logs")
@Tag(name = "Break Log Management", description = "Endpoints for managing driver break logs")
public class BreakLogController {

    @Autowired
    private BreakLogService breakLogService;

    /**
     * Retrieves all break logs with pagination support.
     * 
     * This endpoint provides paginated access to all break logs in the system.
     * Only managers can access all break logs for oversight purposes.
     * 
     * Access: MANAGER role only
     * 
     * @param pageable Pagination and sorting parameters
     * @return Paginated list of break logs
     */
    @GetMapping
    @Operation(
        summary = "Get all break logs", 
        description = "Retrieve paginated list of all break logs (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break logs retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Page<BreakLog>> getAllBreakLogs(Pageable pageable) {
        try {
            Page<BreakLog> breakLogs = breakLogService.getAllBreakLogs(pageable);
            return ResponseEntity.ok(breakLogs);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve break logs: " + e.getMessage());
        }
    }

    /**
     * Retrieves a specific break log by ID.
     * 
     * Drivers can only view their own break logs.
     * Managers can view any break log.
     * 
     * Access: DRIVER (own logs) or MANAGER (all logs)
     * 
     * @param id Break log ID to retrieve
     * @return Break log details
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get break log by ID", 
        description = "Retrieve specific break log details"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break log retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BreakLog.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Break log not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Access denied",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('DRIVER') or hasRole('MANAGER')")
    public ResponseEntity<BreakLog> getBreakLogById(
            @Parameter(description = "Break log ID", required = true)
            @PathVariable Long id
    ) {
        try {
            BreakLog breakLog = breakLogService.findBreakLogById(id);
            return ResponseEntity.ok(breakLog);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve break log: " + e.getMessage());
        }
    }

    /**
     * Retrieves all break logs for a specific driver.
     * 
     * Drivers can only view their own break logs.
     * Managers can view break logs for any driver.
     * 
     * Access: DRIVER (own logs) or MANAGER (all logs)
     * 
     * @param driverId Driver ID to retrieve break logs for
     * @return List of break logs for the specified driver
     */
    @GetMapping("/driver/{driverId}")
    @Operation(
        summary = "Get break logs by driver", 
        description = "Retrieve all break logs for a specific driver"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break logs retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = List.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Driver not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Access denied",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('DRIVER') or hasRole('MANAGER')")
    public ResponseEntity<List<BreakLog>> getBreakLogsByDriver(
            @Parameter(description = "Driver ID", required = true)
            @PathVariable Long driverId
    ) {
        try {
            List<BreakLog> breakLogs = breakLogService.findBreakLogsByDriver(driverId);
            return ResponseEntity.ok(breakLogs);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve break logs: " + e.getMessage());
        }
    }

    /**
     * Retrieves all break logs for a specific vehicle.
     * 
     * This endpoint helps managers track break log history for vehicles.
     * 
     * Access: MANAGER role only
     * 
     * @param vehicleId Vehicle ID to retrieve break logs for
     * @return List of break logs for the specified vehicle
     */
    @GetMapping("/vehicle/{vehicleId}")
    @Operation(
        summary = "Get break logs by vehicle", 
        description = "Retrieve all break logs for a specific vehicle (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break logs retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = List.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Vehicle not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<BreakLog>> getBreakLogsByVehicle(
            @Parameter(description = "Vehicle ID", required = true)
            @PathVariable Long vehicleId
    ) {
        try {
            List<BreakLog> breakLogs = breakLogService.findBreakLogsByVehicle(vehicleId);
            return ResponseEntity.ok(breakLogs);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve break logs: " + e.getMessage());
        }
    }

    /**
     * Retrieves all break logs with a specific status.
     * 
     * This endpoint allows managers to filter break logs by status
     * for review and management purposes.
     * 
     * Access: MANAGER role only
     * 
     * @param status Break status to filter by (OPEN, CLOSED, FLAGGED)
     * @return List of break logs with the specified status
     */
    @GetMapping("/status/{status}")
    @Operation(
        summary = "Get break logs by status", 
        description = "Retrieve all break logs with a specific status (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break logs retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = List.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid status value",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<BreakLog>> getBreakLogsByStatus(
            @Parameter(description = "Break status (OPEN, CLOSED, FLAGGED)", required = true)
            @PathVariable BreakStatus status
    ) {
        try {
            List<BreakLog> breakLogs = breakLogService.findBreakLogsByStatus(status);
            return ResponseEntity.ok(breakLogs);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve break logs: " + e.getMessage());
        }
    }

    /**
     * Starts a new break log for a driver.
     * 
     * This endpoint allows drivers to start a break by creating a new break log
     * with the current timestamp, reason, and location coordinates.
     * 
     * Business Rules:
     * - Driver must be assigned to the vehicle
     * - Reason and location are required
     * - Driver cannot have another open break log
     * 
     * Access: DRIVER role only
     * 
     * @param driverId ID of the driver starting the break
     * @param vehicleId ID of the vehicle being taken on break
     * @param reason Reason for the break (mandatory)
     * @param locationLat Latitude of break location
     * @param locationLng Longitude of break location
     * @return Created break log with status OPEN
     */
    @PostMapping("/start")
    @Operation(
        summary = "Start break log", 
        description = "Start a new break log for a driver (Driver only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break log started successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BreakLog.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid request parameters or business rule violation",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Driver or vehicle not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Driver access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<BreakLog> startBreak(
            @Parameter(description = "Driver ID", required = true)
            @RequestParam Long driverId,
            
            @Parameter(description = "Vehicle ID", required = true)
            @RequestParam Long vehicleId,
            
            @Parameter(description = "Reason for break", required = true)
            @RequestParam String reason,
            
            @Parameter(description = "Latitude of break location", required = true)
            @RequestParam BigDecimal locationLat,
            
            @Parameter(description = "Longitude of break location", required = true)
            @RequestParam BigDecimal locationLng
    ) {
        try {
            BreakLog breakLog = breakLogService.startBreak(driverId, vehicleId, reason, locationLat, locationLng);
            return ResponseEntity.ok(breakLog);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to start break: " + e.getMessage());
        }
    }

    /**
     * Ends an active break log for a driver.
     * 
     * This endpoint allows drivers to end their current break by updating
     * the break log status and setting the end timestamp.
     * 
     * Business Rules:
     * - Break log must exist and be in OPEN status
     * - Only the driver who started the break can end it
     * - Break logs exceeding maximum duration are automatically flagged
     * 
     * Access: DRIVER role only
     * 
     * @param breakLogId ID of the break log to end
     * @param driverId ID of the driver ending the break
     * @return Updated break log with status CLOSED or FLAGGED
     */
    @PutMapping("/{breakLogId}/end")
    @Operation(
        summary = "End break log", 
        description = "End an active break log for a driver (Driver only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break log ended successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BreakLog.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid request or business rule violation",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Break log not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Driver access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<BreakLog> endBreak(
            @Parameter(description = "Break log ID", required = true)
            @PathVariable Long breakLogId,
            
            @Parameter(description = "Driver ID", required = true)
            @RequestParam Long driverId
    ) {
        try {
            BreakLog breakLog = breakLogService.endBreak(breakLogId, driverId);
            return ResponseEntity.ok(breakLog);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to end break: " + e.getMessage());
        }
    }

    /**
     * Flags a break log for manager review.
     * 
     * This endpoint allows managers to flag break logs that require
     * additional review or investigation.
     * 
     * Access: MANAGER role only
     * 
     * @param breakLogId ID of the break log to flag
     * @param reason Optional reason for flagging
     * @return Updated break log with status FLAGGED
     */
    @PutMapping("/{breakLogId}/flag")
    @Operation(
        summary = "Flag break log for review", 
        description = "Flag a break log for manager review (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break log flagged successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BreakLog.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Break log already flagged",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Break log not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<BreakLog> flagBreakLog(
            @Parameter(description = "Break log ID", required = true)
            @PathVariable Long breakLogId,
            
            @Parameter(description = "Reason for flagging")
            @RequestParam(required = false) String reason
    ) {
        try {
            BreakLog breakLog = breakLogService.flagBreakLog(breakLogId, reason);
            return ResponseEntity.ok(breakLog);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to flag break log: " + e.getMessage());
        }
    }

    /**
     * Clears the flag from a break log.
     * 
     * This endpoint allows managers to clear flags from break logs
     * after review is complete.
     * 
     * Access: MANAGER role only
     * 
     * @param breakLogId ID of the break log to unflag
     * @return Updated break log with status CLOSED
     */
    @PutMapping("/{breakLogId}/unflag")
    @Operation(
        summary = "Clear flag from break log", 
        description = "Clear flag from a break log after review (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break log unflagged successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BreakLog.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Break log is not flagged",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Break log not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<BreakLog> unflagBreakLog(
            @Parameter(description = "Break log ID", required = true)
            @PathVariable Long breakLogId
    ) {
        try {
            BreakLog breakLog = breakLogService.unflagBreakLog(breakLogId);
            return ResponseEntity.ok(breakLog);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to unflag break log: " + e.getMessage());
        }
    }

    /**
     * Searches for break logs by date range.
     * 
     * This endpoint provides filtering capabilities for managers
     * to review break logs within specific time periods.
     * 
     * Access: MANAGER role only
     * 
     * @param startDate Start date for search range (yyyy-MM-dd'T'HH:mm:ss)
     * @param endDate End date for search range (yyyy-MM-dd'T'HH:mm:ss)
     * @return List of break logs within the date range
     */
    @GetMapping("/search")
    @Operation(
        summary = "Search break logs by date range", 
        description = "Search break logs within a specific date range (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Break logs retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = List.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid date parameters",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<BreakLog>> searchBreakLogsByDateRange(
            @Parameter(description = "Start date (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date (yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        try {
            List<BreakLog> breakLogs = breakLogService.findBreakLogsByDateRange(startDate, endDate);
            return ResponseEntity.ok(breakLogs);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to search break logs: " + e.getMessage());
        }
    }

    /**
     * Gets summary statistics for break logs.
     * 
     * This endpoint provides aggregate information about break logs
     * for management reporting and dashboard purposes.
     * 
     * Access: MANAGER role only
     * 
     * @return Map containing break log statistics
     */
    @GetMapping("/statistics")
    @Operation(
        summary = "Get break log statistics", 
        description = "Get summary statistics for break logs (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Statistics retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Map.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getBreakLogStatistics() {
        try {
            Map<String, Object> statistics = breakLogService.getBreakLogStatistics();
            return ResponseEntity.ok(statistics);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to get break log statistics: " + e.getMessage());
        }
    }
}
