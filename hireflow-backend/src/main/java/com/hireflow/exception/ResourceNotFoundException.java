package com.hireflow.exception;

/**
 * Thrown when a requested employee id does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
