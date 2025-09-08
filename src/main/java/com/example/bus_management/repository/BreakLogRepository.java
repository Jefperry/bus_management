package com.example.bus_management.repository;

import com.example.bus_management.model.BreakLog;
import com.example.bus_management.model.BreakLog.BreakStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for BreakLog entity operations
 */
@Repository
public interface BreakLogRepository extends JpaRepository<BreakLog, Long> {
    
    /**
     * Find all break logs for a specific driver
     * 
     * @param driverId the ID of the driver
     * @return a list of break logs for the specified driver
     */
    List<BreakLog> findByDriverId(Long driverId);
    
    /**
     * Find all break logs for a specific vehicle
     * 
     * @param vehicleId the ID of the vehicle
     * @return a list of break logs for the specified vehicle
     */
    List<BreakLog> findByVehicleId(Long vehicleId);
    
    /**
     * Find all break logs with a specific status
     * 
     * @param status the status to filter by
     * @return a list of break logs with the specified status
     */
    List<BreakLog> findByStatus(BreakStatus status);
    
    /**
     * Find all break logs for a specific driver with a specific status
     * 
     * @param driverId the ID of the driver
     * @param status the status to filter by
     * @return a list of break logs matching the criteria
     */
    List<BreakLog> findByDriverIdAndStatus(Long driverId, BreakStatus status);
    
    /**
     * Find all break logs within a time range
     * 
     * @param startFrom the starting datetime to filter from
     * @param endTo the ending datetime to filter to
     * @return a list of break logs within the specified time range
     */
    List<BreakLog> findByStartTimeBetween(LocalDateTime startFrom, LocalDateTime endTo);
}
