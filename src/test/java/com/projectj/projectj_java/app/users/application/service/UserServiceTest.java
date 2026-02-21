package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.domain.exception.UserException;
import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private UserService userService;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .build();

        user2 = User.builder()
                .id(2L)
                .name("Jane Doe")
                .email("jane@example.com")
                .build();
    }

    @Test
    @DisplayName("Should return all users from repository")
    void getUsers_Successful() {
        // Arrange
        when(userRepositoryPort.findAll()).thenReturn(Arrays.asList(user1, user2));

        // Act
        List<User> result = userService.getUsers();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Doe", result.get(1).getName());
        verify(userRepositoryPort, times(1)).findAll();
    }

    @Test
    @DisplayName("Should throw UserException when repository fails")
    void getUsers_ThrowsException() {
        // Arrange
        when(userRepositoryPort.findAll()).thenThrow(new RuntimeException("DB Error"));

        // Act & Assert
        UserException exception = assertThrows(UserException.class, () -> userService.getUsers());
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("unexpected error"));
        verify(userRepositoryPort, times(1)).findAll();
    }
}
