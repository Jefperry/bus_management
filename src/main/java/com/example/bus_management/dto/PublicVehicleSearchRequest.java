package com.example.bus_management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO for public vehicle search and filtering criteria.
 * Used by passengers to search for vehicles based on various parameters.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 4
 */
@Schema(description = "Search criteria for filtering vehicles")
public class PublicVehicleSearchRequest {

    @Schema(description = "Route ID to filter by", example = "1")
    private Long routeId;

    @Schema(description = "Route code to filter by", example = "R001")
    private String routeCode;

    @Schema(description = "Minimum passenger capacity", example = "30")
    private Integer minCapacity;

    @Schema(description = "Maximum passenger capacity", example = "60")
    private Integer maxCapacity;

    @Schema(description = "Vehicle model to search for", example = "Mercedes")
    private String model;

    @Schema(description = "Vehicle status (always ACTIVE for public queries)", example = "ACTIVE")
    private String status = "ACTIVE"; // Default to ACTIVE for public queries

    // Constructors
    public PublicVehicleSearchRequest() {}

    // Getters and Setters
    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }

    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }

    public Integer getMinCapacity() { return minCapacity; }
    public void setMinCapacity(Integer minCapacity) { this.minCapacity = minCapacity; }

    public Integer getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(Integer maxCapacity) { this.maxCapacity = maxCapacity; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}