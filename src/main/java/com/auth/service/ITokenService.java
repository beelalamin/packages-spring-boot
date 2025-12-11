package com.auth.service;

import com.auth.model.Token;
import com.auth.model.User;

/**
 * SERVICE INTERFACE: Token Service
 * Defines the contract for token management operations.
 */
public interface ITokenService {

    /**
     * Save user token to database
     */
    void saveUserToken(User user, String jwtToken);

    /**
     * Revoke all valid tokens for a user
     */
    void revokeAllUserTokens(User user);

    /**
     * Check if token is valid (not expired/revoked)
     */
    boolean isTokenValid(String token);

    /**
     * Find token by token string
     */
    Token findByToken(String token);

    /**
     * Revoke token - Refresh Token
     */
    void revokeTokenByValue(String token);

}