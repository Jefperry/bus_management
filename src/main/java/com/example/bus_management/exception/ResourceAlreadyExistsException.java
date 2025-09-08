package com.example.bus_management.exception;

/**
 * Exception thrown when a resource already exists.
 */
public class ResourceAlreadyExistsException extends RuntimeException {

    /**
     * Creates a new ResourceAlreadyExistsException with the specified message.
     *
     * @param message the detail message
     */
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }

    /**
     * Creates a new ResourceAlreadyExistsException for a specific resource type and identifier field.
     *
     * @param resourceType the type of resource
     * @param field the identifier field name
     * @param value the identifier field value
     * @return a new ResourceAlreadyExistsException
     */
    public static ResourceAlreadyExistsException create(String resourceType, String field, String value) {
        return new ResourceAlreadyExistsException(resourceType + " with " + field + " '" + value + "' already exists");
    }
}
