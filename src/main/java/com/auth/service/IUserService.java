package com.auth.service;

import com.auth.view.dto.UserDTO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * SERVICE INTERFACE: User Service
 * Defines the contract for user management operations.
 */

public interface IUserService {

    /**
     * Get user by email
     */
    @NotNull
    UserDTO getCurrentUser(String email);

    /**
     * Get user by ID
     */
    @NotNull
    UserDTO getUserById(Long userId);

    /**
     * Get all users (admin only)
     */
    @NotNull
    List<UserDTO> getAllUsers();

    /**
     * Update user information
     */
    @NotNull
    UserDTO updateUser(String email, UserDTO userDTO);

    /**
     * Delete user
     */
    void deleteUser(Long userId);
}