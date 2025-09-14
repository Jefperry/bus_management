package com.example.bus_management.dto;

import java.util.Map;

/**
 * Standardized API response wrapper for all REST endpoints.
 * 
 * This class provides a consistent response format across the entire application,
 * ensuring that all API responses have the same structure and include:
 * - Success/failure status
 * - Descriptive message
 * - Actual data payload
 * - Optional metadata for additional context
 * 
 * Benefits:
 * - Consistent API contract for frontend developers
 * - Standardized error handling
 * - Additional metadata support for pagination, counts, etc.
 * - Clear separation between response status and HTTP status codes
 * 
 * Usage Examples:
 * 
 * Success Response:
 * ```java
 * return new ApiResponse<>(true, "User created successfully", user, 
 *                         Map.of("userId", user.getId()));
 * ```
 * 
 * Error Response:
 * ```java
 * return new ApiResponse<>(false, "User not found", null, 
 *                         Map.of("requestedId", userId));
 * ```
 * 
 * @param <T> The type of data being returned in the response
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 1
 */
public class ApiResponse<T> {
    
    /**
     * Indicates whether the operation was successful.
     * true = operation completed successfully
     * false = operation failed or encountered an error
     */
    private boolean success;
    
    /**
     * Human-readable message describing the result of the operation.
     * Should be descriptive enough for both developers and end users.
     */
    private String message;
    
    /**
     * The actual data payload being returned.
     * Can be null in case of errors or operations that don't return data.
     */
    private T data;
    
    /**
     * Optional metadata providing additional context about the response.
     * Common use cases:
     * - Pagination information (totalPages, currentPage, hasNext, etc.)
     * - Count information (totalItems, filteredCount, etc.)
     * - Timestamps (generatedAt, processingTime, etc.)
     * - Request context (requestId, version, etc.)
     */
    private Map<String, Object> metadata;

    // ===========================
    // CONSTRUCTORS
    // ===========================

    /**
     * Default constructor for frameworks and serialization.
     */
    public ApiResponse() {
    }

    /**
     * Minimal constructor for simple responses without metadata.
     * 
     * @param success Whether the operation was successful
     * @param message Descriptive message
     * @param data The response data
     */
    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.metadata = null;
    }

    /**
     * Full constructor with all response components.
     * 
     * @param success Whether the operation was successful
     * @param message Descriptive message
     * @param data The response data
     * @param metadata Additional context information
     */
    public ApiResponse(boolean success, String message, T data, Map<String, Object> metadata) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.metadata = metadata;
    }

    // ===========================
    // STATIC FACTORY METHODS
    // ===========================

    /**
     * Creates a successful response with data.
     * 
     * @param <T> The type of data
     * @param message Success message
     * @param data The response data
     * @return ApiResponse indicating success
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /**
     * Creates a successful response with data and metadata.
     * 
     * @param <T> The type of data
     * @param message Success message
     * @param data The response data
     * @param metadata Additional context information
     * @return ApiResponse indicating success
     */
    public static <T> ApiResponse<T> success(String message, T data, Map<String, Object> metadata) {
        return new ApiResponse<>(true, message, data, metadata);
    }

    /**
     * Creates a successful response without data (for operations like delete).
     * 
     * @param message Success message
     * @return ApiResponse indicating success without data
     */
    public static ApiResponse<Void> success(String message) {
        return new ApiResponse<>(true, message, null);
    }

    /**
     * Creates an error response without data.
     * 
     * @param message Error message
     * @return ApiResponse indicating failure
     */
    public static ApiResponse<Void> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    /**
     * Creates an error response with metadata for additional context.
     * 
     * @param message Error message
     * @param metadata Error context information
     * @return ApiResponse indicating failure with context
     */
    public static ApiResponse<Void> error(String message, Map<String, Object> metadata) {
        return new ApiResponse<>(false, message, null, metadata);
    }

    /**
     * Creates an error response with partial data (useful for validation errors).
     * 
     * @param <T> The type of data
     * @param message Error message
     * @param data Partial or error-related data
     * @param metadata Error context information
     * @return ApiResponse indicating failure with data
     */
    public static <T> ApiResponse<T> error(String message, T data, Map<String, Object> metadata) {
        return new ApiResponse<>(false, message, data, metadata);
    }

    // ===========================
    // GETTERS AND SETTERS
    // ===========================

    /**
     * Gets the success status of the operation.
     * 
     * @return true if operation was successful, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Sets the success status of the operation.
     * 
     * @param success success status
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Gets the descriptive message for the operation result.
     * 
     * @return operation result message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the descriptive message for the operation result.
     * 
     * @param message operation result message
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the response data payload.
     * 
     * @return response data
     */
    public T getData() {
        return data;
    }

    /**
     * Sets the response data payload.
     * 
     * @param data response data
     */
    public void setData(T data) {
        this.data = data;
    }

    /**
     * Gets the response metadata.
     * 
     * @return metadata map
     */
    public Map<String, Object> getMetadata() {
        return metadata;
    }

    /**
     * Sets the response metadata.
     * 
     * @param metadata metadata map
     */
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    // ===========================
    // UTILITY METHODS
    // ===========================

    /**
     * Checks if this response has metadata.
     * 
     * @return true if metadata is present and not empty
     */
    public boolean hasMetadata() {
        return metadata != null && !metadata.isEmpty();
    }

    /**
     * Checks if this response has data.
     * 
     * @return true if data is present (not null)
     */
    public boolean hasData() {
        return data != null;
    }

    /**
     * Adds a single metadata entry to the response.
     * If metadata map doesn't exist, it will be created.
     * 
     * @param key metadata key
     * @param value metadata value
     * @return this ApiResponse for method chaining
     */
    public ApiResponse<T> addMetadata(String key, Object value) {
        if (this.metadata == null) {
            this.metadata = new java.util.HashMap<>();
        }
        this.metadata.put(key, value);
        return this;
    }

    /**
     * Adds multiple metadata entries to the response.
     * If metadata map doesn't exist, it will be created.
     * 
     * @param additionalMetadata metadata entries to add
     * @return this ApiResponse for method chaining
     */
    public ApiResponse<T> addMetadata(Map<String, Object> additionalMetadata) {
        if (additionalMetadata != null && !additionalMetadata.isEmpty()) {
            if (this.metadata == null) {
                this.metadata = new java.util.HashMap<>();
            }
            this.metadata.putAll(additionalMetadata);
        }
        return this;
    }

    // ===========================
    // OBJECT OVERRIDES
    // ===========================

    /**
     * String representation of the API response for debugging.
     * 
     * @return string representation
     */
    @Override
    public String toString() {
        return String.format(
            "ApiResponse{success=%s, message='%s', hasData=%s, hasMetadata=%s}",
            success, message, hasData(), hasMetadata()
        );
    }

    /**
     * Equality comparison based on all fields.
     * 
     * @param obj object to compare
     * @return true if objects are equal
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        ApiResponse<?> that = (ApiResponse<?>) obj;
        
        if (success != that.success) return false;
        if (message != null ? !message.equals(that.message) : that.message != null) return false;
        if (data != null ? !data.equals(that.data) : that.data != null) return false;
        return metadata != null ? metadata.equals(that.metadata) : that.metadata == null;
    }

    /**
     * Hash code calculation based on all fields.
     * 
     * @return hash code
     */
    @Override
    public int hashCode() {
        int result = (success ? 1 : 0);
        result = 31 * result + (message != null ? message.hashCode() : 0);
        result = 31 * result + (data != null ? data.hashCode() : 0);
        result = 31 * result + (metadata != null ? metadata.hashCode() : 0);
        return result;
    }
}
