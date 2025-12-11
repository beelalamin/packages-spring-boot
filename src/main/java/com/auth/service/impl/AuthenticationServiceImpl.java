package com.auth.service.impl;

import com.auth.exception.EmailAlreadyExistsException;
import com.auth.exception.InvalidCredentialsException;
import com.auth.model.Role;
import com.auth.model.User;
import com.auth.repository.IUserRepository;
import com.auth.service.IAuthenticationService;
import com.auth.service.IJwtService;
import com.auth.service.ITokenService;
import com.auth.view.dto.AuthResponseDTO;
import com.auth.view.dto.LoginRequestDTO;
import com.auth.view.dto.RegisterRequestDTO;
import com.auth.view.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SERVICE IMPLEMENTATION: Authentication Service
 * Implements business logic for authentication operations.
 *
 * This is where the core business logic resides, completely separated
 * from controllers and repositories.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements IAuthenticationService {

    // Dependency injection through constructor (abstraction via interfaces)
    private final IUserRepository userRepository;
    private final ITokenService tokenService;
    private final IJwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    /**
     * BUSINESS LOGIC: Register new user
     * 1. Check if email already exists
     * 2. Create and save user entity
     * 3. Generate tokens
     * 4. Save token to database
     * 5. Return response
     */
    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        log.info("Processing registration for email: {}", request.getEmail());

        // Business rule: Email must be unique
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: Email already exists - {}", request.getEmail());
            throw new EmailAlreadyExistsException("Email already registered");
        }

        // Create user entity from DTO
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_USER) // Default role
                .enabled(true)
                .accountNonLocked(true)
                .build();

        // Persist user
        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getEmail());

        // Generate tokens
        String accessToken = jwtService.generateToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .authorities(user.getRole().name())
                        .build()
        );
        String refreshToken = jwtService.generateRefreshToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .authorities(user.getRole().name())
                        .build()
        );

        // Save token
        tokenService.saveUserToken(savedUser, accessToken);

        // Build and return response DTO
        return buildAuthResponse(savedUser, accessToken, refreshToken);
    }

    /**
     * BUSINESS LOGIC: Authenticate user
     * 1. Authenticate credentials
     * 2. Load user from database
     * 3. Revoke existing tokens
     * 4. Generate new tokens
     * 5. Save new token
     * 6. Return response
     */
    @Override
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO request) {
        log.info("Processing login for email: {}", request.getEmail());

        try {
            // Authenticate user credentials
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (AuthenticationException e) {
            log.warn("Login failed for email: {}", request.getEmail());
            throw new InvalidCredentialsException("Invalid email or password");
        }

        // Load user from database
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        log.info("User authenticated successfully: {}", user.getEmail());

        // Revoke old tokens
        tokenService.revokeAllUserTokens(user);

        // Generate new tokens
        String accessToken = jwtService.generateToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .authorities(user.getRole().name())
                        .build()
        );
        String refreshToken = jwtService.generateRefreshToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .authorities(user.getRole().name())
                        .build()
        );

        // Save new token
        tokenService.saveUserToken(user, accessToken);

        // Return response
        return buildAuthResponse(user, accessToken, refreshToken);
    }

    /**
     * BUSINESS LOGIC: Refresh access token
     * 1. Extract and validate refresh token
     * 2. Load user
     * 3. Generate new access token
     * 4. Revoke old tokens
     * 5. Save new token
     * 6. Return response
     */
    @Override
    @Transactional
    public AuthResponseDTO refreshToken(String refreshToken) {
        log.info("Processing token refresh");

        // Extract username from refresh token
        String userEmail = jwtService.extractUsername(refreshToken);

        if (userEmail == null) {
            log.warn("Invalid refresh token provided");
            throw new InvalidCredentialsException("Invalid refresh token");
        }

        // Load user
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        // Validate refresh token
        if (!jwtService.isTokenValid(refreshToken,
                org.springframework.security.core.userdetails.User.builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .authorities(user.getRole().name())
                        .build())) {
            log.warn("Invalid or expired refresh token for user: {}", userEmail);
            throw new InvalidCredentialsException("Invalid or expired refresh token");
        }

        log.info("Refresh token validated successfully for user: {}", userEmail);

        // Generate new access token
        String accessToken = jwtService.generateToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .authorities(user.getRole().name())
                        .build()
        );

        // Revoke old tokens and save new one
        tokenService.revokeAllUserTokens(user);
        tokenService.saveUserToken(user, accessToken);

        // Return response with new access token and same refresh token
        return buildAuthResponse(user, accessToken, refreshToken);
    }
    /**
     * BUSINESS LOGIC: Revoke user tokens (logout)
     */
    @Override
    @Transactional
    public void revokeUserTokens(String email) {
        log.info("Revoking tokens for user: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        tokenService.revokeAllUserTokens(user);

        log.info("Tokens revoked successfully for user: {}", email);
    }

    private AuthResponseDTO buildAuthResponse(User user, String accessToken, String refreshToken) {
        UserDTO userDTO = UserDTO.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();

        return AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationTime())
                .user(userDTO)
                .build();
    }
}