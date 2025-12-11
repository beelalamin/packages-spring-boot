package com.auth.service.impl;

import com.auth.exception.ResourceNotFoundException;
import com.auth.model.User;
import com.auth.repository.IUserRepository;
import com.auth.service.IUserService;
import com.auth.view.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * SERVICE IMPLEMENTATION: User Service
 * Implements business logic for user management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final IUserRepository userRepository;

    /**
     * BUSINESS LOGIC: Get current user by email
     */
    @Override
    @Transactional(readOnly = true)
    public UserDTO getCurrentUser(String email) {
        log.info("Fetching user by email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return mapToDTO(user);
    }

    /**
     * BUSINESS LOGIC: Get user by ID
     */
    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long userId) {
        log.info("Fetching user by ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return mapToDTO(user);
    }

    /**
     * BUSINESS LOGIC: Get all users (admin operation)
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        log.info("Fetching all users");

        return userRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * BUSINESS LOGIC: Update user information
     */
    @Override
    @Transactional
    public UserDTO updateUser(String email, UserDTO userDTO) {
        log.info("Updating user: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Update only allowed fields
        if (userDTO.getFirstName() != null) {
            user.setFirstName(userDTO.getFirstName());
        }
        if (userDTO.getLastName() != null) {
            user.setLastName(userDTO.getLastName());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", email);

        return mapToDTO(updatedUser);
    }

    /**
     * BUSINESS LOGIC: Delete user
     */
    @Override
    @Transactional
    public void deleteUser(Long userId) {
        log.info("Deleting user with ID: {}", userId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        userRepository.deleteById(userId);
        log.info("User deleted successfully: {}", userId);
    }

    /**
     * HELPER METHOD: Map User entity to UserDTO
     */
    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}