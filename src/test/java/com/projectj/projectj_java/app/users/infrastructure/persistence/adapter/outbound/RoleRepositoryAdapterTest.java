package com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.outbound.RoleRepositoryAdapter;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.RoleEntity;
import com.projectj.projectj_java.app.users.infrastructure.persistence.mapper.RolePersistenceMapper;
import com.projectj.projectj_java.app.users.infrastructure.persistence.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleRepositoryAdapterTest {

    @Mock
    private RoleRepository repository;
    @Mock
    private RolePersistenceMapper mapper;

    @InjectMocks
    private RoleRepositoryAdapter adapter;

    private Role domain;
    private RoleEntity entity;

    @BeforeEach
    void setUp() {
        domain = Role.builder().id(1L).name("ROLE").build();
        entity = RoleEntity.builder().id(1L).name("ROLE").build();
    }

    @Test
    void save_ShouldInteractWithRepositoryAndMapper() {
        when(mapper.toEntity(domain)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domain);

        Role result = adapter.save(domain);

        assertNotNull(result);
        verify(repository).save(entity);
    }

    @Test
    void findAll_ShouldReturnMappedList() {
        when(repository.findAll()).thenReturn(java.util.List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        java.util.List<Role> result = adapter.findAll();

        assertFalse(result.isEmpty());
    }

    @Test
    void deleteById_ShouldCallRepository() {
        doNothing().when(repository).deleteById(1L);

        adapter.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void findById_ShouldReturnMappedDomain() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Role> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("ROLE", result.get().getName());
    }
}
