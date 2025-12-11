package com.auth.service;

import com.auth.view.dto.AuthResponseDTO;
import com.auth.view.dto.LoginRequestDTO;
import com.auth.view.dto.RegisterRequestDTO;

/**
 * SERVICE INTERFACE: Authentication Service
 * Defines the contract for authentication operations.
 * This abstraction allows for multiple implementations and easier testing.
 */
public interface IAuthenticationService {

    /**
     * Register a new user in the system
     * @param request User registration data
     * @return Authentication response with tokens
     */
    AuthResponseDTO register(RegisterRequestDTO request);

    /**
     * Authenticate user and generate tokens
     * @param request User login credentials
     * @return Authentication response with tokens
     */
    AuthResponseDTO login(LoginRequestDTO request);

    /**
     * Refresh access token using refresh token
     * @param refreshToken Valid refresh token
     * @return New authentication response with tokens
     */
    AuthResponseDTO refreshToken(String refreshToken);

    /**
     * Revoke user tokens (logout)
     * @param email User email
     */
    void revokeUserTokens(String email);
}