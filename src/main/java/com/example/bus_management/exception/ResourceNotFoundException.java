package com.example.bus_management.exception;

/**
 * Exception thrown when a requested resource is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Creates a new ResourceNotFoundException with the specified message.
     *
     * @param message the detail message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Creates a new ResourceNotFoundException for a specific resource type and ID.
     *
     * @param resourceType the type of resource
     * @param resourceId the ID of the resource
     * @return a new ResourceNotFoundException
     */
    public static ResourceNotFoundException create(String resourceType, Long resourceId) {
        return new ResourceNotFoundException(resourceType + " with ID " + resourceId + " not found");
    }

    /**
     * Creates a new ResourceNotFoundException for a specific resource type and identifier field.
     *
     * @param resourceType the type of resource
     * @param field the identifier field name
     * @param value the identifier field value
     * @return a new ResourceNotFoundException
     */
    public static ResourceNotFoundException create(String resourceType, String field, String value) {
        return new ResourceNotFoundException(resourceType + " with " + field + " '" + value + "' not found");
    }
}
