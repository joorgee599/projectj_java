package com.projectj.projectj_java.app.auth.application.service;

import com.projectj.projectj_java.app.auth.api.dto.request.LoginRequest;
import com.projectj.projectj_java.app.auth.api.dto.response.LoginResponse;
import com.projectj.projectj_java.app.auth.api.dto.response.LogoutResponse;
import com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = new User("test@test.com", "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    @Test
    @DisplayName("Should login successfully and return LoginResponse")
    void login_Successful() {
        LoginRequest request = new LoginRequest("test@test.com", "password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtils.generateToken(userDetails)).thenReturn("mock-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock-token", response.token());
        assertEquals("test@test.com", response.email());
        assertTrue(response.roles().contains("ADMIN"));
    }

    @Test
    @DisplayName("Should logout successfully and return LogoutResponse")
    void logout_Successful() {
        String token = "valid-jwt-token";
        
        doNothing().when(tokenBlacklistService).blacklistToken(token);
        
        LogoutResponse response = authService.logout(token);

        assertNotNull(response);
        assertTrue(response.success());
        assertEquals("Logout successful", response.message());
        verify(tokenBlacklistService, times(1)).blacklistToken(token);
    }

    @Test
    @DisplayName("Should throw exception when logout with null token")
    void logout_WithNullToken_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> authService.logout(null));
    }

    @Test
    @DisplayName("Should throw exception when logout with empty token")
    void logout_WithEmptyToken_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> authService.logout(""));
    }
}
