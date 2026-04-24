package com.smartcampus.exceptions;

public class ResourceNotFoundException extends RuntimeException {
    private final String resourceType;
    private final String id;

    public ResourceNotFoundException(String resourceType, String id) {
        super(resourceType + " with id '" + id + "' was not found.");
        this.resourceType = resourceType;
        this.id = id;
    }

    public String getResourceType() { return resourceType; }
    public String getId() { return id; }
}
