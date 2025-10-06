package com.example.bus_management.dto;

import com.example.bus_management.model.Vehicle;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Public DTO for Vehicle information exposed to passengers.
 * Contains only safe, public information without sensitive details.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 4
 */
@Schema(description = "Public vehicle information for passengers")
public class PublicVehicleResponse {

    @Schema(description = "Vehicle ID", example = "1")
    private Long id;

    @Schema(description = "Vehicle plate number", example = "ABC-1234")
    private String plateNumber;

    @Schema(description = "Vehicle model", example = "Mercedes-Benz Citaro")
    private String model;

    @Schema(description = "Passenger capacity", example = "45")
    private Integer capacity;

    @Schema(description = "Current vehicle status", example = "ACTIVE")
    private String status;

    @Schema(description = "Assigned route information")
    private PublicRouteInfo assignedRoute;

    /**
     * Nested class for route information in vehicle response
     */
    @Schema(description = "Basic route information")
    public static class PublicRouteInfo {
        
        @Schema(description = "Route ID", example = "1")
        private Long id;
        
        @Schema(description = "Route code", example = "R001")
        private String code;
        
        @Schema(description = "Route name", example = "Downtown Express")
        private String name;

        // Constructors
        public PublicRouteInfo() {}

        public PublicRouteInfo(Long id, String code, String name) {
            this.id = id;
            this.code = code;
            this.name = name;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    // Constructors
    public PublicVehicleResponse() {}

    public PublicVehicleResponse(Vehicle vehicle) {
        this.id = vehicle.getId();
        this.plateNumber = vehicle.getPlateNumber();
        this.model = vehicle.getModel();
        this.capacity = vehicle.getCapacity();
        this.status = vehicle.getStatus().toString();
        
        if (vehicle.getRoute() != null) {
            this.assignedRoute = new PublicRouteInfo(
                vehicle.getRoute().getId(),
                vehicle.getRoute().getCode(),
                vehicle.getRoute().getName()
            );
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public PublicRouteInfo getAssignedRoute() { return assignedRoute; }
    public void setAssignedRoute(PublicRouteInfo assignedRoute) { this.assignedRoute = assignedRoute; }
}