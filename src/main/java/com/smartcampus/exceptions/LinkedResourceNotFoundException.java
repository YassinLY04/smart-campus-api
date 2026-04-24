package com.smartcampus.exceptions;

public class LinkedResourceNotFoundException extends RuntimeException {
    private final String fieldName;
    private final String missingId;

    public LinkedResourceNotFoundException(String fieldName, String missingId) {
        super("Linked resource not found: field '" + fieldName + "' references unknown id '" + missingId + "'.");
        this.fieldName = fieldName;
        this.missingId = missingId;
    }

    public String getFieldName() { return fieldName; }
    public String getMissingId() { return missingId; }
}
