package com.projectj.projectj_java.app.users.application.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Should login successfully (placeholder logic)")
    void login_Successful() {
        // AuthService currently has placeholder logic
        assertDoesNotThrow(() -> authService.login());
    }
}
