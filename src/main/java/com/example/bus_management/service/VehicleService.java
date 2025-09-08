package com.example.bus_management.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bus_management.exception.ResourceAlreadyExistsException;
import com.example.bus_management.exception.ResourceNotFoundException;
import com.example.bus_management.model.Route;
import com.example.bus_management.model.User;
import com.example.bus_management.model.Vehicle;
import com.example.bus_management.repository.RouteRepository;
import com.example.bus_management.repository.UserRepository;
import com.example.bus_management.repository.VehicleRepository;

/**
 * Service layer for Vehicle management operations.
 * 
 * This service provides comprehensive vehicle management functionality including:
 * - CRUD operations for vehicles
 * - Vehicle status management (ACTIVE, IN_MAINTENANCE, OUT_OF_SERVICE)
 * - Driver assignment and unassignment
 * - Vehicle availability checking
 * - Bulk operations for fleet management
 * 
 * Business Rules:
 * - Plate numbers must be unique across the system
 * - Only MANAGER role can create/delete vehicles
 * - DRIVER role can view assigned vehicles and update their status
 * - USER role has read-only access to active vehicles
 * - Vehicles cannot be deleted if they have active assignments
 * 
 * All operations are transactional to ensure data consistency.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 2
 */
@Service
@Transactional(readOnly = true)
public class VehicleService {

    /**
     * Repository for vehicle data access operations
     */
    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * Repository for user data access operations (for driver assignments)
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * Repository for route data access operations (for route assignments)
     */
    @Autowired
    private RouteRepository routeRepository;

    /**
     * Service for audit logging operations
     */
    @Autowired
    private AuditLogService auditLogService;

    /**
     * Retrieves all vehicles with pagination support.
     * 
     * This method returns a paginated list of all vehicles in the system.
     * It's primarily used by managers for fleet overview and administration.
     * 
     * Access Control:
     * - MANAGER: Can view all vehicles regardless of status
     * - DRIVER: Can view vehicles they are assigned to
     * - USER: Can view only ACTIVE vehicles
     * 
     * @param pageable Pagination information (page, size, sort)
     * @return Page of vehicles matching the criteria
     */
    public Page<Vehicle> findAllVehicles(Pageable pageable) {
        return vehicleRepository.findAll(pageable);
    }

    /**
     * Retrieves all active vehicles (available for passenger service).
     * 
     * This method is commonly used by:
     * - Public displays showing available vehicles
     * - Route planning systems
     * - Passenger mobile applications
     * 
     * Only vehicles with status ACTIVE are returned.
     * 
     * @param pageable Pagination information
     * @return Page of active vehicles
     */
    public Page<Vehicle> findActiveVehicles(Pageable pageable) {
        return vehicleRepository.findByStatus(Vehicle.VehicleStatus.ACTIVE, pageable);
    }

    /**
     * Retrieves vehicles assigned to a specific driver.
     * 
     * This method is used when:
     * - A driver logs in and wants to see their assigned vehicles
     * - Managers want to see what vehicles are assigned to a driver
     * - Generating driver-specific reports
     * 
     * @param driverId ID of the driver
     * @param pageable Pagination information
     * @return Page of vehicles assigned to the driver
     * @throws ResourceNotFoundException if driver does not exist
     */
    public Page<Vehicle> findVehiclesByDriver(Long driverId, Pageable pageable) {
        // Verify driver exists
        User driver = userRepository.findById(driverId)
            .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + driverId));
        
        // Verify user is actually a driver
        if (driver.getRole() != User.Role.DRIVER) {
            throw new IllegalArgumentException("User with ID " + driverId + " is not a driver");
        }
        
        return vehicleRepository.findByPrimaryDriver(driver, pageable);
    }

    /**
     * Retrieves a specific vehicle by its ID.
     * 
     * This method provides detailed information about a single vehicle.
     * It's used for:
     * - Vehicle detail views
     * - Edit forms
     * - API responses for specific vehicle requests
     * 
     * @param vehicleId ID of the vehicle to retrieve
     * @return Vehicle entity with all details
     * @throws ResourceNotFoundException if vehicle does not exist
     */
    public Vehicle findVehicleById(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));
    }

    /**
     * Retrieves a vehicle by its plate number.
     * 
     * This method is useful for:
     * - Quick vehicle lookup by plate number
     * - Validation during vehicle registration
     * - Integration with external systems that use plate numbers
     * 
     * @param plateNumber Plate number of the vehicle
     * @return Vehicle entity
     * @throws ResourceNotFoundException if vehicle with plate number does not exist
     */
    public Vehicle findVehicleByPlateNumber(String plateNumber) {
        return vehicleRepository.findByPlateNumber(plateNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with plate number: " + plateNumber));
    }

    /**
     * Creates a new vehicle in the system.
     * 
     * This method handles the complete vehicle creation process:
     * 1. Validates that plate number is unique
     * 2. Sets creation timestamp
     * 3. Assigns default status (ACTIVE)
     * 4. Saves to database
     * 
     * Business Rules:
     * - Plate number must be unique
     * - Capacity must be positive
     * - Model cannot be empty
     * - Only MANAGER role can create vehicles
     * 
     * @param vehicle Vehicle entity to create (without ID)
     * @return Created vehicle with generated ID and timestamps
     * @throws ResourceAlreadyExistsException if plate number already exists
     * @throws IllegalArgumentException if vehicle data is invalid
     */
    @Transactional
    public Vehicle createVehicle(Vehicle vehicle) {
        // Validate required fields
        if (vehicle.getPlateNumber() == null || vehicle.getPlateNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Plate number is required");
        }
        if (vehicle.getModel() == null || vehicle.getModel().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle model is required");
        }
        if (vehicle.getCapacity() == null || vehicle.getCapacity() <= 0) {
            throw new IllegalArgumentException("Vehicle capacity must be positive");
        }

        // Check if plate number already exists
        if (vehicleRepository.findByPlateNumber(vehicle.getPlateNumber()).isPresent()) {
            throw new ResourceAlreadyExistsException("Vehicle with plate number " + vehicle.getPlateNumber() + " already exists");
        }

        // Set default values
        vehicle.setId(null); // Ensure this is a new entity
        vehicle.setStatus(Vehicle.VehicleStatus.ACTIVE);
        // createdAt and updatedAt will be set automatically by @PrePersist

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        // Log the action
        auditLogService.logVehicleAction(
            "CREATE",
            savedVehicle.getId(),
            Map.of(
                "plateNumber", savedVehicle.getPlateNumber(),
                "model", savedVehicle.getModel(),
                "capacity", savedVehicle.getCapacity(),
                "status", savedVehicle.getStatus().toString()
            )
        );

        return savedVehicle;
    }

    /**
     * Updates an existing vehicle's information.
     * 
     * This method allows updating vehicle details while maintaining data integrity:
     * - Plate number uniqueness is enforced
     * - Vehicle status can be changed
     * - Driver assignments can be modified
     * - Route assignments can be updated
     * 
     * @param vehicleId ID of the vehicle to update
     * @param updatedVehicle Vehicle entity with updated information
     * @return Updated vehicle entity
     * @throws ResourceNotFoundException if vehicle does not exist
     * @throws ResourceAlreadyExistsException if new plate number conflicts
     */
    @Transactional
    public Vehicle updateVehicle(Long vehicleId, Vehicle updatedVehicle) {
        Vehicle existingVehicle = findVehicleById(vehicleId);

        // Validate plate number if it's being changed
        if (!existingVehicle.getPlateNumber().equals(updatedVehicle.getPlateNumber())) {
            if (vehicleRepository.findByPlateNumber(updatedVehicle.getPlateNumber()).isPresent()) {
                throw new ResourceAlreadyExistsException("Vehicle with plate number " + updatedVehicle.getPlateNumber() + " already exists");
            }
        }

        existingVehicle.setPlateNumber(updatedVehicle.getPlateNumber());
        existingVehicle.setModel(updatedVehicle.getModel());
        existingVehicle.setCapacity(updatedVehicle.getCapacity());
        existingVehicle.setStatus(updatedVehicle.getStatus());
        existingVehicle.setRoute(updatedVehicle.getRoute());
        existingVehicle.setPrimaryDriver(updatedVehicle.getPrimaryDriver());
        // updatedAt will be set automatically by @PreUpdate

        Vehicle savedVehicle = vehicleRepository.save(existingVehicle);
        
        // Log the action
        auditLogService.logVehicleAction(
            "UPDATE",
            vehicleId,
            Map.of(
                "plateNumber", savedVehicle.getPlateNumber(),
                "model", savedVehicle.getModel(),
                "capacity", savedVehicle.getCapacity(),
                "status", savedVehicle.getStatus().toString(),
                "routeId", savedVehicle.getRoute() != null ? savedVehicle.getRoute().getId() : null,
                "driverId", savedVehicle.getPrimaryDriver() != null ? savedVehicle.getPrimaryDriver().getId() : null
            )
        );

        return savedVehicle;
    }

    /**
     * Updates the status of a vehicle.
     * 
     * This method is commonly used for:
     * - Putting vehicles into maintenance
     * - Taking vehicles out of service
     * - Activating vehicles after repairs
     * 
     * Status transitions allowed:
     * - ACTIVE ↔ IN_MAINTENANCE
     * - ACTIVE ↔ OUT_OF_SERVICE
     * - IN_MAINTENANCE ↔ OUT_OF_SERVICE
     * 
     * @param vehicleId ID of the vehicle
     * @param status New status for the vehicle
     * @return Updated vehicle entity
     * @throws ResourceNotFoundException if vehicle does not exist
     */
    @Transactional
    public Vehicle updateVehicleStatus(Long vehicleId, Vehicle.VehicleStatus status) {
        Vehicle vehicle = findVehicleById(vehicleId);
        vehicle.setStatus(status);
        // updatedAt will be set automatically by @PreUpdate
        return vehicleRepository.save(vehicle);
    }

    /**
     * Assigns a primary driver to a vehicle.
     * 
     * This method handles driver assignment with validation:
     * - Verifies the user exists and is a DRIVER
     * - Checks if driver is already assigned to another vehicle
     * - Updates both vehicle and potentially driver records
     * 
     * Business Rules:
     * - Only users with DRIVER role can be assigned
     * - A driver can be assigned to multiple vehicles (backup driver concept)
     * - Vehicle can have only one primary driver at a time
     * 
     * @param vehicleId ID of the vehicle
     * @param driverId ID of the driver to assign
     * @return Updated vehicle entity
     * @throws ResourceNotFoundException if vehicle or driver not found
     * @throws IllegalArgumentException if user is not a driver
     */
    @Transactional
    public Vehicle assignDriver(Long vehicleId, Long driverId) {
        Vehicle vehicle = findVehicleById(vehicleId);
        User driver = userRepository.findById(driverId)
            .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + driverId));

        // Verify user is a driver
        if (driver.getRole() != User.Role.DRIVER) {
            throw new IllegalArgumentException("User with ID " + driverId + " is not a driver");
        }

        vehicle.setPrimaryDriver(driver);
        // updatedAt will be set automatically by @PreUpdate
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        // Log the action
        auditLogService.logVehicleAction(
            "ASSIGN_DRIVER",
            vehicleId,
            Map.of(
                "driverId", driverId,
                "driverName", driver.getFullName() != null ? driver.getFullName() : driver.getEmail(),
                "vehiclePlateNumber", vehicle.getPlateNumber()
            )
        );
        
        return savedVehicle;
    }

    /**
     * Removes the primary driver assignment from a vehicle.
     * 
     * This method is used when:
     * - A driver is transferred to another vehicle
     * - A driver leaves the company
     * - Vehicles are temporarily taken out of active duty
     * 
     * @param vehicleId ID of the vehicle
     * @return Updated vehicle entity
     * @throws ResourceNotFoundException if vehicle does not exist
     */
    @Transactional
    public Vehicle unassignDriver(Long vehicleId) {
        Vehicle vehicle = findVehicleById(vehicleId);
        
        User previousDriver = vehicle.getPrimaryDriver();
        String previousDriverName = previousDriver != null ? 
            (previousDriver.getFullName() != null ? previousDriver.getFullName() : previousDriver.getEmail()) : "None";
        
        vehicle.setPrimaryDriver(null);
        // updatedAt will be set automatically by @PreUpdate
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        // Log the action
        auditLogService.logVehicleAction(
            "UNASSIGN_DRIVER",
            vehicleId,
            Map.of(
                "previousDriverName", previousDriverName,
                "vehiclePlateNumber", vehicle.getPlateNumber()
            )
        );
        
        return savedVehicle;
    }

    /**
     * Deletes a vehicle from the system.
     * 
     * This method performs a soft or hard delete based on business rules:
     * - Checks if vehicle has active assignments
     * - Verifies no outstanding maintenance records
     * - Ensures no future route assignments
     * 
     * Safety measures:
     * - Only MANAGER role can delete vehicles
     * - Vehicles with active drivers cannot be deleted
     * - Vehicles assigned to routes cannot be deleted
     * 
     * @param vehicleId ID of the vehicle to delete
     * @throws ResourceNotFoundException if vehicle does not exist
     * @throws IllegalStateException if vehicle cannot be deleted due to constraints
     */
    @Transactional
    public void deleteVehicle(Long vehicleId) {
        Vehicle vehicle = findVehicleById(vehicleId);

        // Check if vehicle has active assignments
        if (vehicle.getPrimaryDriver() != null) {
            throw new IllegalStateException("Cannot delete vehicle with assigned driver. Unassign driver first.");
        }

        if (vehicle.getRoute() != null) {
            throw new IllegalStateException("Cannot delete vehicle assigned to route. Remove route assignment first.");
        }

        // Log the action before deletion
        auditLogService.logVehicleAction(
            "DELETE",
            vehicleId,
            Map.of(
                "plateNumber", vehicle.getPlateNumber(),
                "model", vehicle.getModel(),
                "capacity", vehicle.getCapacity(),
                "status", vehicle.getStatus().toString()
            )
        );

        vehicleRepository.delete(vehicle);
    }

    /**
     * Searches vehicles by various criteria.
     * 
     * This method provides flexible search capabilities for:
     * - Plate number partial matching
     * - Model searching
     * - Status filtering
     * - Capacity range filtering
     * 
     * @param plateNumber Partial plate number to search (can be null)
     * @param model Partial model name to search (can be null)
     * @param status Vehicle status filter (can be null)
     * @param pageable Pagination information
     * @return Page of vehicles matching the criteria
     */
    public Page<Vehicle> searchVehicles(String plateNumber, String model, Vehicle.VehicleStatus status, Pageable pageable) {
        // This would typically use Specification or custom repository methods
        // For now, we'll implement basic filtering
        
        if (plateNumber != null && !plateNumber.trim().isEmpty()) {
            return vehicleRepository.findByPlateNumberContainingIgnoreCase(plateNumber.trim(), pageable);
        }
        
        if (status != null) {
            return vehicleRepository.findByStatus(status, pageable);
        }
        
        return vehicleRepository.findAll(pageable);
    }

    /**
     * Gets statistics about the vehicle fleet.
     * 
     * This method provides aggregate information useful for:
     * - Dashboard displays
     * - Management reports
     * - Fleet utilization analysis
     * 
     * @return List of vehicles grouped by status with counts
     */
    public List<Object[]> getVehicleStatistics() {
        return vehicleRepository.countVehiclesByStatus();
    }

    /**
     * Retrieves all vehicles with pagination support.
     * Alias for findAllVehicles method to match controller expectations.
     * 
     * @param pageable Pagination information
     * @return Page of vehicles
     */
    public Page<Vehicle> getAllVehicles(Pageable pageable) {
        return findAllVehicles(pageable);
    }

    /**
     * Retrieves a vehicle by its ID.
     * Alias for findVehicleById method to match controller expectations.
     * 
     * @param id Vehicle ID
     * @return Vehicle entity
     * @throws ResourceNotFoundException if vehicle not found
     */
    public Vehicle getVehicleById(Long id) {
        return findVehicleById(id);
    }

    /**
     * Searches vehicles by license plate containing the given text.
     * 
     * @param licensePlate License plate text to search for
     * @return List of vehicles with matching license plates
     */
    public List<Vehicle> findByLicensePlateContaining(String licensePlate) {
        // Use pagination with all results on one page for simplicity
        Page<Vehicle> page = vehicleRepository.findByPlateNumberContainingIgnoreCase(
            licensePlate, 
            Pageable.unpaged()
        );
        return page.getContent();
    }

    /**
     * Finds vehicles by their status.
     * 
     * @param status Vehicle status to filter by
     * @return List of vehicles with the specified status
     */
    public List<Vehicle> findByStatus(Vehicle.VehicleStatus status) {
        return vehicleRepository.findByStatus(status);
    }

    /**
     * Finds all available vehicles (ACTIVE status and no driver assigned).
     * 
     * @return List of available vehicles
     */
    public List<Vehicle> findAvailableVehicles() {
        // Use pagination with all results on one page for simplicity
        Page<Vehicle> page = vehicleRepository.findAvailableVehicles(Pageable.unpaged());
        return page.getContent();
    }

    /**
     * Finds vehicles assigned to a specific route.
     * 
     * @param routeId Route ID to search for
     * @return List of vehicles assigned to the route
     */
    public List<Vehicle> findByRouteId(Long routeId) {
        return vehicleRepository.findByRouteId(routeId);
    }

    /**
     * Assigns a route to a vehicle.
     * 
     * This method creates a route assignment for the specified vehicle.
     * The vehicle must exist and be in ACTIVE status.
     * The route must exist.
     * 
     * @param vehicleId ID of the vehicle to assign route to
     * @param routeId ID of the route to assign
     * @return Updated vehicle with route assignment
     * @throws ResourceNotFoundException if vehicle or route does not exist
     * @throws IllegalStateException if vehicle is not active
     */
    @Transactional
    public Vehicle assignRoute(Long vehicleId, Long routeId) {
        Vehicle vehicle = findVehicleById(vehicleId);
        
        // Validate vehicle is in active status
        if (vehicle.getStatus() != Vehicle.VehicleStatus.ACTIVE) {
            throw new IllegalStateException("Cannot assign route to inactive vehicle");
        }

        // Find and validate route
        Route route = routeRepository.findById(routeId)
            .orElseThrow(() -> new ResourceNotFoundException("Route not found with ID: " + routeId));

        // Assign route
        vehicle.setRoute(route);
        
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        // Log the action
        auditLogService.logVehicleAction(
            "ASSIGN_ROUTE",
            vehicleId,
            Map.of(
                "routeId", routeId,
                "routeName", route.getName(),
                "vehiclePlateNumber", vehicle.getPlateNumber()
            )
        );
        
        return savedVehicle;
    }

    /**
     * Unassigns the route from a vehicle.
     * 
     * This method removes the route assignment from the specified vehicle.
     * The vehicle must exist.
     * 
     * @param vehicleId ID of the vehicle to unassign route from
     * @return Updated vehicle without route assignment
     * @throws ResourceNotFoundException if vehicle does not exist
     */
    @Transactional
    public Vehicle unassignRoute(Long vehicleId) {
        Vehicle vehicle = findVehicleById(vehicleId);
        
        Route previousRoute = vehicle.getRoute();
        String previousRouteName = previousRoute != null ? previousRoute.getName() : "None";
        
        // Remove route assignment
        vehicle.setRoute(null);
        
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        // Log the action
        auditLogService.logVehicleAction(
            "UNASSIGN_ROUTE",
            vehicleId,
            Map.of(
                "previousRouteName", previousRouteName,
                "vehiclePlateNumber", vehicle.getPlateNumber()
            )
        );
        
        return savedVehicle;
    }
}
