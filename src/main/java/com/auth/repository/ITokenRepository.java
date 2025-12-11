package com.auth.repository;

import com.auth.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY INTERFACE: Token Repository
 * Defines the contract for Token data access operations.
 */
@Repository
public interface ITokenRepository extends JpaRepository<Token, Long> {

    /**
     * Find all valid (non-expired, non-revoked) tokens for a user
     * Custom JPQL query for complex token retrieval
     */
    @Query("""
        SELECT t FROM Token t 
        WHERE t.user.id = :userId 
        AND (t.expired = false OR t.revoked = false)
    """)
    List<Token> findAllValidTokensByUser(@Param("userId") Long userId);

    /**
     * Find token by token string
     */
    Optional<Token> findByToken(String token);

    /**
     * Revoke all expired, revoked tokens
     * Daily at 2 AM
     */
    @Modifying
    @Query("DELETE FROM Token t WHERE (t.expired = true OR t.revoked = true) AND t.createdAt < :cutoffDate")
    int deleteExpiredTokens(@Param("cutoffDate") LocalDateTime cutoffDate);
}