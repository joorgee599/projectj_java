package com.projectj.projectj_java.app.auth.application.service;

import com.projectj.projectj_java.app.auth.infrastructure.persistence.entity.TokenBlacklistEntity;
import com.projectj.projectj_java.app.auth.infrastructure.persistence.repository.TokenBlacklistRepository;
import com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenBlacklistService {

    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final JwtUtils jwtUtils;

    @Transactional
    public void blacklistToken(String token) {
        try {
            String email = jwtUtils.extractUsername(token);
            Date expirationDate = jwtUtils.extractExpiration(token);
            
            LocalDateTime expiresAt = expirationDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            TokenBlacklistEntity blacklistEntity = TokenBlacklistEntity.builder()
                    .token(token)
                    .email(email)
                    .blacklistedAt(LocalDateTime.now())
                    .expiresAt(expiresAt)
                    .build();

            tokenBlacklistRepository.save(blacklistEntity);
            log.info("Token blacklisted for user: {}", email);
        } catch (Exception e) {
            log.error("Error blacklisting token", e);
            throw new RuntimeException("Failed to blacklist token", e);
        }
    }

    public boolean isTokenBlacklisted(String token) {
        return tokenBlacklistRepository.existsByToken(token);
    }

    @Scheduled(cron = "0 0 2 * * *") // Ejecuta diariamente a las 2 AM
    @Transactional
    public void cleanupExpiredTokens() {
        try {
            tokenBlacklistRepository.deleteExpiredTokens(LocalDateTime.now());
            log.info("Expired tokens cleaned up successfully");
        } catch (Exception e) {
            log.error("Error cleaning up expired tokens", e);
        }
    }
}
