package com.auth.repository;

import com.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * REPOSITORY INTERFACE: User Repository
 * Defines the contract for User data access operations.
 * JpaRepository provides basic CRUD operations automatically.
 */
@Repository
public interface IUserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email address
     * Spring Data JPA automatically implements this based on method name
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if user exists by email
     */
    boolean existsByEmail(String email);
}