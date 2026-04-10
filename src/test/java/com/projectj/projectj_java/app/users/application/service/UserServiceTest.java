package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.domain.exception.UserException;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.domain.port.out.PasswordHasherPort;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.UserClientPort;
import com.projectj.projectj_java.app.users.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private RoleRepositoryPort roleRepositoryPort;

    @Mock
    private com.projectj.projectj_java.app.users.domain.port.out.PermissionRepositoryPort permissionRepositoryPort;

    @Mock
    private PasswordHasherPort passwordHasherPort;

    @Mock
    private UserClientPort userClientPort;

    @InjectMocks
    private UserService userService;

    private User user1;
    private User user2;
    private Role adminRole;
    private Role userRole;

    @BeforeEach
    void setUp() {
        adminRole = Role.builder()
                .id(1L)
                .name("ADMIN")
                .build();

        userRole = Role.builder()
                .id(2L)
                .name("USER")
                .build();

        user1 = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .password("password123")
                .status(1)
                .roles(new HashSet<>(Arrays.asList(adminRole)))
                .build();

        user2 = User.builder()
                .id(2L)
                .name("Jane Doe")
                .email("jane@example.com")
                .password("password456")
                .status(1)
                .roles(new HashSet<>(Arrays.asList(userRole)))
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

    @Test
    @DisplayName("Should create user successfully with role")
    void create_Successful() {
        // Arrange
        User newUser = User.builder()
                .name("New User")
                .email("newuser@example.com")
                .password("plainPassword")
                .build();

        when(userRepositoryPort.existsByEmail("newuser@example.com")).thenReturn(false);
        when(roleRepositoryPort.findById(1L)).thenReturn(Optional.of(adminRole));
        when(passwordHasherPort.hash("plainPassword")).thenReturn("hashedPassword");
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        // Act
        User result = userService.create(newUser, Set.of(1L), new HashSet<>());

        // Assert
        assertNotNull(result);
        assertEquals("hashedPassword", result.getPassword());
        assertEquals(1, result.getStatus());
        assertNotNull(result.getRoles());
        assertTrue(result.getRoles().contains(adminRole));
        verify(userRepositoryPort, times(1)).existsByEmail("newuser@example.com");
        verify(roleRepositoryPort, times(1)).findById(1L);
        verify(passwordHasherPort, times(1)).hash("plainPassword");
        verify(userRepositoryPort, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when creating user with existing email")
    void create_EmailAlreadyExists() {
        // Arrange
        User newUser = User.builder()
                .name("New User")
                .email("john@example.com")
                .password("plainPassword")
                .build();

        when(userRepositoryPort.existsByEmail("john@example.com")).thenReturn(true);

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.create(newUser, Set.of(1L), new HashSet<>()));
        
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("email"));
        verify(userRepositoryPort, times(1)).existsByEmail("john@example.com");
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when creating user with non-existent role")
    void create_RoleNotFound() {
        // Arrange
        User newUser = User.builder()
                .name("New User")
                .email("newuser@example.com")
                .password("plainPassword")
                .build();

        when(userRepositoryPort.existsByEmail("newuser@example.com")).thenReturn(false);
        when(roleRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.create(newUser, Set.of(999L), new HashSet<>()));
        
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("role"));
        verify(userRepositoryPort, times(1)).existsByEmail("newuser@example.com");
        verify(roleRepositoryPort, times(1)).findById(999L);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user successfully")
    void update_Successful() {
        // Arrange
        User updateData = User.builder()
                .name("Updated Name")
                .email("updated@example.com")
                .password("newPassword")
                .status(0)
                .build();

        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user1));
        when(userRepositoryPort.existsByEmail("updated@example.com")).thenReturn(false);
        when(roleRepositoryPort.findById(2L)).thenReturn(Optional.of(userRole));
        when(passwordHasherPort.hash("newPassword")).thenReturn("hashedNewPassword");
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.update(1L, updateData, Set.of(2L), new HashSet<>());

        // Assert
        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        assertEquals("updated@example.com", result.getEmail());
        assertEquals("hashedNewPassword", result.getPassword());
        assertEquals(0, result.getStatus());
        assertTrue(result.getRoles().contains(userRole));
        verify(userRepositoryPort, times(1)).findById(1L);
        verify(userRepositoryPort, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent user")
    void update_UserNotFound() {
        // Arrange
        User updateData = User.builder()
                .name("Updated Name")
                .build();

        when(userRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.update(999L, updateData, Set.of(1L), new HashSet<>()));
        
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
        verify(userRepositoryPort, times(1)).findById(999L);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when updating with existing email")
    void update_EmailAlreadyExists() {
        // Arrange
        User updateData = User.builder()
                .email("jane@example.com") // user2's email
                .build();

        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user1));
        when(userRepositoryPort.existsByEmail("jane@example.com")).thenReturn(true);

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.update(1L, updateData, new HashSet<>(), new HashSet<>()));
        
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("email"));
        verify(userRepositoryPort, times(1)).findById(1L);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should delete user successfully")
    void delete_Successful() {
        // Arrange
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user1));
        doNothing().when(userRepositoryPort).softDeleteById(1L);
        doNothing().when(userClientPort).softDeleteClientByUserId(1L);

        // Act
        userService.delete(1L);

        // Assert
        verify(userRepositoryPort, times(1)).findById(1L);
        verify(userRepositoryPort, times(1)).softDeleteById(1L);
        verify(userClientPort, times(1)).softDeleteClientByUserId(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent user")
    void delete_UserNotFound() {
        // Arrange
        when(userRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.delete(999L));
        
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
        verify(userRepositoryPort, times(1)).findById(999L);
        verify(userRepositoryPort, never()).softDeleteById(anyLong());
    }

    @Test
    @DisplayName("Should get user by ID successfully")
    void getById_Successful() {
        // Arrange
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user1));

        // Act
        User result = userService.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        verify(userRepositoryPort, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when getting non-existent user")
    void getById_NotFound() {
        // Arrange
        when(userRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.getById(999L));
        
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
        verify(userRepositoryPort, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should update user status successfully")
    void updateStatus_Successful() {
        // Arrange
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user1));
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.updateStatus(1L, 0);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getStatus());
        verify(userRepositoryPort, times(1)).findById(1L);
        verify(userRepositoryPort, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when updating status of non-existent user")
    void updateStatus_UserNotFound() {
        // Arrange
        when(userRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.updateStatus(999L, 0));
        
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
        verify(userRepositoryPort, times(1)).findById(999L);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should assign role to user successfully")
    void assignRole_Successful() {
        // Arrange
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user1));
        when(roleRepositoryPort.findById(2L)).thenReturn(Optional.of(userRole));
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.assignRole(1L, 2L);

        // Assert
        assertNotNull(result);
        assertTrue(result.getRoles().contains(userRole));
        verify(userRepositoryPort, times(1)).findById(1L);
        verify(roleRepositoryPort, times(1)).findById(2L);
        verify(userRepositoryPort, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when assigning role to non-existent user")
    void assignRole_UserNotFound() {
        // Arrange
        when(userRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.assignRole(999L, 2L));
        
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
        verify(userRepositoryPort, times(1)).findById(999L);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when assigning non-existent role")
    void assignRole_RoleNotFound() {
        // Arrange
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user1));
        when(roleRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.assignRole(1L, 999L));
        
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("role"));
        verify(userRepositoryPort, times(1)).findById(1L);
        verify(roleRepositoryPort, times(1)).findById(999L);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should remove role from user successfully")
    void removeRole_Successful() {
        // Arrange
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user1));
        when(roleRepositoryPort.findById(1L)).thenReturn(Optional.of(adminRole));
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.removeRole(1L, 1L);

        // Assert
        assertNotNull(result);
        assertFalse(result.getRoles().contains(adminRole));
        verify(userRepositoryPort, times(1)).findById(1L);
        verify(roleRepositoryPort, times(1)).findById(1L);
        verify(userRepositoryPort, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when removing role from non-existent user")
    void removeRole_UserNotFound() {
        // Arrange
        when(userRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        UserException exception = assertThrows(UserException.class, 
                () -> userService.removeRole(999L, 1L));
        
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
        verify(userRepositoryPort, times(1)).findById(999L);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should save user with hashed password")
    void saveUser_HashPassword() {
        // Arrange
        User userToSave = User.builder()
                .name("New User")
                .email("new@example.com")
                .password("plainPassword")
                .build();

        when(passwordHasherPort.hash("plainPassword")).thenReturn("hashedPassword");
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        // Act
        User result = userService.saveUser(userToSave);

        // Assert
        assertNotNull(result);
        assertEquals("hashedPassword", result.getPassword());
        verify(passwordHasherPort, times(1)).hash("plainPassword");
        verify(userRepositoryPort, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should save user without hashing when password is null")
    void saveUser_NoPasswordHash() {
        // Arrange
        User userToSave = User.builder()
                .id(1L)
                .name("Existing User")
                .email("existing@example.com")
                .password(null)
                .build();

        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.saveUser(userToSave);

        // Assert
        assertNotNull(result);
        assertNull(result.getPassword());
        verify(passwordHasherPort, never()).hash(anyString());
        verify(userRepositoryPort, times(1)).save(any(User.class));
    }
}
