package com.auth.exception;

/**
 * EXCEPTION: Resource Not Found
 * Thrown when a requested resource doesn't exist
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}