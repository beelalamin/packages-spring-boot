package com.auth.service.impl;

import com.auth.model.Token;
import com.auth.model.TokenType;
import com.auth.model.User;
import com.auth.repository.ITokenRepository;
import com.auth.service.IJwtService;
import com.auth.service.ITokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * SERVICE IMPLEMENTATION: Token Service
 * Implements business logic for token management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements ITokenService {

    private final ITokenRepository tokenRepository;
    private final IJwtService jwtService;

    /**
     * BUSINESS LOGIC: Save user token to database
     */
    @Override
    @Transactional
    public void saveUserToken(User user, String jwtToken) {
        log.info("Saving token for user: {}", user.getEmail());

        Token token = Token.builder()
                .user(user)
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtService.getExpirationTime() / 1000))
                .build();

        tokenRepository.save(token);
        log.info("Token saved successfully for user: {}", user.getEmail());
    }

    /**
     * BUSINESS LOGIC: Revoke all valid tokens for a user
     */
    @Override
    @Transactional
    public void revokeAllUserTokens(User user) {
        log.info("Revoking all tokens for user: {}", user.getEmail());

        List<Token> validUserTokens = tokenRepository.findAllValidTokensByUser(user.getId());

        if (validUserTokens.isEmpty()) {
            log.info("No valid tokens found for user: {}", user.getEmail());
            return;
        }

        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });

        tokenRepository.saveAll(validUserTokens);
        log.info("Revoked {} tokens for user: {}", validUserTokens.size(), user.getEmail());
    }

    /**
     * BUSINESS LOGIC: Check if token is valid
     */
    @Override
    public boolean isTokenValid(String token) {
        return tokenRepository.findByToken(token)
                .map(t -> !t.getExpired() && !t.getRevoked())
                .orElse(false);
    }

    /**
     * BUSINESS LOGIC: Find token by token string
     */
    @Override
    public Token findByToken(String token) {
        return tokenRepository.findByToken(token).orElse(null);
    }

    /**
     * BUSINESS LOGIC: Revoke token - Refresh Token
     */
    @Override
    @Transactional
    public void revokeTokenByValue(String token) {
        tokenRepository.findByToken(token).ifPresent(t -> {
            t.setRevoked(true);
            t.setExpired(true);
            tokenRepository.save(t);
        });
    }
}
