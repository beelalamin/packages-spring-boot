package com.auth.config;

import com.auth.repository.ITokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupScheduler {

    private final ITokenRepository tokenRepository;

    /**
     * Clean up expired/revoked tokens daily at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Starting token cleanup job");

        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
        int deletedCount = tokenRepository.deleteExpiredTokens(cutoffDate);

        log.info("Token cleanup completed. Deleted {} expired tokens", deletedCount);
    }
}