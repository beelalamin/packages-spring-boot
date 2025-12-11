package com.auth.service;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * SERVICE INTERFACE: JWT Service
 * Defines the contract for JWT token operations.
 */
public interface IJwtService {

    /**
     * Extract username from JWT token
     */
    String extractUsername(String token);

    /**
     * Generate access token for user
     */
    String generateToken(UserDetails userDetails);

    /**
     * Generate refresh token for user
     */
    String generateRefreshToken(UserDetails userDetails);

    /**
     * Validate if token is valid for user
     */
    boolean isTokenValid(String token, UserDetails userDetails);

    /**
     * Get token expiration time in milliseconds
     */
    long getExpirationTime();
}