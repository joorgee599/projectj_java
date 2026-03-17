package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.port.out.PermissionRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import com.projectj.projectj_java.app.users.domain.exception.UserException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
    private RoleRepositoryPort roleRepositoryPort;
    @Mock
    private PermissionRepositoryPort permissionRepositoryPort;

    @InjectMocks
    private RoleService service;

    private Role role;
    private Permission permission;

    @BeforeEach
    void setUp() {
        permission = Permission.builder().id(1L).name("READ").build();
        role = Role.builder()
                .id(1L)
                .name("ADMIN")
                .permissions(new HashSet<>())
                .build();
    }

    @Test
    void create_ShouldSaveRole_WhenNotExists() {
        when(roleRepositoryPort.findByName(role.getName())).thenReturn(Optional.empty());
        when(roleRepositoryPort.save(any())).thenReturn(role);

        Role result = service.create(role);

        assertNotNull(result);
        assertEquals(role.getName(), result.getName());
    }

    @Test
    void update_ShouldSaveUpdatedRole() {
        when(roleRepositoryPort.findById(1L)).thenReturn(Optional.of(role));
        when(roleRepositoryPort.save(any())).thenReturn(role);

        Role result = service.update(1L, role);

        assertNotNull(result);
        verify(roleRepositoryPort).save(any());
    }

    @Test
    void delete_ShouldCallRepository() {
        when(roleRepositoryPort.findById(1L)).thenReturn(Optional.of(role));
        doNothing().when(roleRepositoryPort).deleteById(1L);

        service.delete(1L);

        verify(roleRepositoryPort).deleteById(1L);
    }

    @Test
    void getById_ShouldReturnRole() {
        when(roleRepositoryPort.findById(1L)).thenReturn(Optional.of(role));

        Role result = service.getById(1L);

        assertNotNull(result);
    }

    @Test
    void getAll_ShouldReturnList() {
        when(roleRepositoryPort.findAll()).thenReturn(List.of(role));

        List<Role> result = service.getAll();

        assertFalse(result.isEmpty());
    }

    @Test
    void addPermission_ShouldSyncCorrectly() {
        when(roleRepositoryPort.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepositoryPort.findById(1L)).thenReturn(Optional.of(permission));
        when(roleRepositoryPort.save(any())).thenReturn(role);

        Role result = service.addPermission(1L, 1L);

        assertTrue(result.getPermissions().contains(permission));
        verify(roleRepositoryPort).save(role);
    }

    @Test
    void removePermission_ShouldUpdateCorrectly() {
        role.getPermissions().add(permission);
        when(roleRepositoryPort.findById(1L)).thenReturn(Optional.of(role));
        when(roleRepositoryPort.save(any())).thenReturn(role);

        Role result = service.removePermission(1L, 1L);

        assertFalse(result.getPermissions().contains(permission));
    }
}
