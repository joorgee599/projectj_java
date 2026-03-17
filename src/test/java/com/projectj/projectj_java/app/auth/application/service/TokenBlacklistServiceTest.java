package com.projectj.projectj_java.app.auth.application.service;

import com.projectj.projectj_java.app.auth.infrastructure.persistence.entity.TokenBlacklistEntity;
import com.projectj.projectj_java.app.auth.infrastructure.persistence.repository.TokenBlacklistRepository;
import com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenBlacklistServiceTest {

    @Mock
    private TokenBlacklistRepository tokenBlacklistRepository;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private TokenBlacklistService tokenBlacklistService;

    private String testToken;
    private String testEmail;
    private Date expirationDate;

    @BeforeEach
    void setUp() {
        testToken = "test-jwt-token";
        testEmail = "test@test.com";
        expirationDate = new Date(System.currentTimeMillis() + 86400000); // 24 hours
    }

    @Test
    @DisplayName("Should blacklist token successfully")
    void blacklistToken_Successful() {
        when(jwtUtils.extractUsername(testToken)).thenReturn(testEmail);
        when(jwtUtils.extractExpiration(testToken)).thenReturn(expirationDate);
        when(tokenBlacklistRepository.save(any(TokenBlacklistEntity.class)))
                .thenReturn(new TokenBlacklistEntity());

        assertDoesNotThrow(() -> tokenBlacklistService.blacklistToken(testToken));

        verify(jwtUtils, times(1)).extractUsername(testToken);
        verify(jwtUtils, times(1)).extractExpiration(testToken);
        verify(tokenBlacklistRepository, times(1)).save(any(TokenBlacklistEntity.class));
    }

    @Test
    @DisplayName("Should return true when token is blacklisted")
    void isTokenBlacklisted_WhenTokenExists_ShouldReturnTrue() {
        when(tokenBlacklistRepository.existsByToken(testToken)).thenReturn(true);

        boolean result = tokenBlacklistService.isTokenBlacklisted(testToken);

        assertTrue(result);
        verify(tokenBlacklistRepository, times(1)).existsByToken(testToken);
    }

    @Test
    @DisplayName("Should return false when token is not blacklisted")
    void isTokenBlacklisted_WhenTokenDoesNotExist_ShouldReturnFalse() {
        when(tokenBlacklistRepository.existsByToken(testToken)).thenReturn(false);

        boolean result = tokenBlacklistService.isTokenBlacklisted(testToken);

        assertFalse(result);
        verify(tokenBlacklistRepository, times(1)).existsByToken(testToken);
    }

    @Test
    @DisplayName("Should cleanup expired tokens")
    void cleanupExpiredTokens_Successful() {
        doNothing().when(tokenBlacklistRepository).deleteExpiredTokens(any());

        assertDoesNotThrow(() -> tokenBlacklistService.cleanupExpiredTokens());

        verify(tokenBlacklistRepository, times(1)).deleteExpiredTokens(any());
    }
}
