package com.auth.exception;

/**
 * EXCEPTION: Invalid Credentials
 * Thrown when authentication fails
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}