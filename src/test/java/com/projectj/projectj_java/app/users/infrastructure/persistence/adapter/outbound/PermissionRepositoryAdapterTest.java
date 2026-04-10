package com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.outbound.PermissionRepositoryAdapter;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.PermissionEntity;
import com.projectj.projectj_java.app.users.infrastructure.persistence.mapper.PermissionPersistenceMapper;
import com.projectj.projectj_java.app.users.infrastructure.persistence.repository.PermissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PermissionRepositoryAdapterTest {

    @Mock
    private PermissionRepository repository;
    @Mock
    private PermissionPersistenceMapper mapper;

    @InjectMocks
    private PermissionRepositoryAdapter adapter;

    private Permission domain;
    private PermissionEntity entity;

    @BeforeEach
    void setUp() {
        domain = Permission.builder().id(1L).name("PERMISSION").build();
        entity = PermissionEntity.builder().id(1L).name("PERMISSION").build();
    }

    @Test
    void save_ShouldInteractWithRepositoryAndMapper() {
        when(mapper.toEntity(domain)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domain);

        Permission result = adapter.save(domain);

        assertNotNull(result);
        verify(repository).save(any());
        verify(mapper).toEntity(any());
        verify(mapper).toDomain(any());
    }

    @Test
    void findAll_ShouldReturnMappedList() {
        when(repository.findAll()).thenReturn(java.util.List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        java.util.List<Permission> result = adapter.findAll();

        assertFalse(result.isEmpty());
    }

    @Test
    void findAllPaged_ShouldReturnMappedPage() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(java.util.List.of(entity), pageable, 1));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Page<Permission> result = adapter.findAll(pageable);

        assertFalse(result.isEmpty());
        assertEquals(1, result.getContent().size());
    }

    @Test
    void findByName_ShouldReturnMappedDomain() {
        when(repository.findByName("PERMISSION")).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Permission> result = adapter.findByName("PERMISSION");

        assertTrue(result.isPresent());
        assertEquals("PERMISSION", result.get().getName());
    }
}
