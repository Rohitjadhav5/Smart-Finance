package com.finance.exception;

/**
 * Exception thrown when a requested resource is not found.
 * Demonstrates: Entity-specific exception
 */
public class ResourceNotFoundException extends FinanceException {
    private final String resourceType;
    private final Object resourceId;

    public ResourceNotFoundException(String resourceType, Object resourceId) {
        super(String.format("%s with ID '%s' not found", resourceType, resourceId), "NOT_FOUND");
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    public ResourceNotFoundException(String message) {
        super(message, "NOT_FOUND");
        this.resourceType = null;
        this.resourceId = null;
    }

    public String getResourceType() {
        return resourceType;
    }

    public Object getResourceId() {
        return resourceId;
    }
}
