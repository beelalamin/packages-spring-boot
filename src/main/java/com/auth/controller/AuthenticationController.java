package com.auth.controller;

import com.auth.helper.AuthenticationHelper;
import com.auth.service.IAuthenticationService;
import com.auth.view.dto.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * CONTROLLER: Authentication Controller
 * Handles all authentication-related HTTP requests.
 * This is the entry point for authentication operations.
 *
 * Responsibilities:
 * - Receive HTTP requests
 * - Validate request data
 * - Delegate to service layer
 * - Format and return responses
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    // Dependency injection of service interface (abstraction)
    private final IAuthenticationService authenticationService;
    private final AuthenticationHelper authenticationHelper;

    /**
     * Register new user endpoint
     * POST /api/v1/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> register(
            @Valid @RequestBody RegisterRequestDTO request,
            HttpServletResponse response
    ) {
        AuthResponseDTO authResponse = authenticationService.register(request);

        // Set refresh token as HTTP-only cookie
        authenticationHelper.setRefreshTokenCookie(response, authResponse.getRefreshToken());

        // Remove refresh token from response body
        authResponse.setRefreshToken(null);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", authResponse));
    }

    /**
     * Login endpoint
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO request,
            HttpServletResponse response
    ) {
        AuthResponseDTO authResponse = authenticationService.login(request);

        // Set refresh token as HTTP-only cookie
        authenticationHelper.setRefreshTokenCookie(response, authResponse.getRefreshToken());

        // Remove refresh token from response body
        authResponse.setRefreshToken(null);

        return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));
    }

    /**
     * Refresh token endpoint
     * POST /api/v1/auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> refreshToken(
            @CookieValue(name = "refresh_token") String refreshToken,
            HttpServletResponse response
    ) {
        AuthResponseDTO authResponse = authenticationService.refreshToken(refreshToken);

        // Set refresh token as HTTP-only cookie
        authenticationHelper.setRefreshTokenCookie(response, authResponse.getRefreshToken());

        authResponse.setRefreshToken(null);

        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", authResponse));
    }

    /**
     * Logout endpoint
     * POST /api/v1/auth/logout
     * The actual logout is handled by LogoutHandler in security config
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(name = "refresh_token", required = false) String refreshToken,
            HttpServletResponse response
    ) {
        if (refreshToken != null) {
            authenticationService.revokeUserTokens(refreshToken);
        }

        // Clear the cookie
        authenticationHelper.clearRefreshTokenCookie(response);

        return ResponseEntity.ok(ApiResponse.success("Logout successful", null));
    }

}