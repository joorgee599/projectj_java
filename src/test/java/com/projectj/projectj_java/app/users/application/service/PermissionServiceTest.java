package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.port.out.PermissionRepositoryPort;
import com.projectj.projectj_java.app.users.domain.exception.UserException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PermissionServiceTest {

    @Mock
    private PermissionRepositoryPort repositoryPort;

    @InjectMocks
    private PermissionService service;

    private Permission permission;

    @BeforeEach
    void setUp() {
        permission = Permission.builder()
                .id(1L)
                .name("READ_USER")
                .description("Can read users")
                .module("USERS")
                .build();
    }

    @Test
    void create_ShouldSavePermission_WhenNotExists() {
        when(repositoryPort.findByName(permission.getName())).thenReturn(Optional.empty());
        when(repositoryPort.save(any())).thenReturn(permission);

        Permission result = service.create(permission);

        assertNotNull(result);
        assertEquals(permission.getName(), result.getName());
        verify(repositoryPort).save(any());
    }

    @Test
    void create_ShouldThrowException_WhenAlreadyExists() {
        when(repositoryPort.findByName(permission.getName())).thenReturn(Optional.of(permission));

        UserException exception = assertThrows(UserException.class, () -> service.create(permission));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void getById_ShouldReturnPermission_WhenExists() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(permission));

        Permission result = service.getById(1L);

        assertEquals(permission.getName(), result.getName());
    }

    @Test
    void getById_ShouldThrowException_WhenNotExists() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserException.class, () -> service.getById(1L));
    }

    @Test
    void update_ShouldSaveUpdatedPermission() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(permission));
        when(repositoryPort.save(any())).thenReturn(permission);

        Permission result = service.update(1L, permission);

        assertNotNull(result);
        verify(repositoryPort).save(any());
    }

    @Test
    void delete_ShouldCallRepository() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(permission));
        doNothing().when(repositoryPort).deleteById(1L);

        service.delete(1L);

        verify(repositoryPort).deleteById(1L);
    }

    @Test
    void getAll_ShouldReturnList() {
        when(repositoryPort.findAll()).thenReturn(List.of(permission));

        List<Permission> result = service.getAll();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }
}
