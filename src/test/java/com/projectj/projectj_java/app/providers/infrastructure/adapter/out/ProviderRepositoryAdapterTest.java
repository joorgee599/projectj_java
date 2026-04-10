package com.projectj.projectj_java.app.providers.infrastructure.adapter.out;

import com.projectj.projectj_java.app.providers.domain.model.Provider;
import com.projectj.projectj_java.app.providers.infrastructure.entity.ProviderEntity;
import com.projectj.projectj_java.app.providers.infrastructure.mapper.ProviderPersistenceMapper;
import com.projectj.projectj_java.app.providers.infrastructure.repository.JpaProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderRepositoryAdapterTest {

    @Mock
    private JpaProviderRepository repository;

    @Mock
    private ProviderPersistenceMapper mapper;

    @InjectMocks
    private ProviderRepositoryAdapter adapter;

    private ProviderEntity entity;
    private Provider domain;

    @BeforeEach
    void setUp() {
        entity = ProviderEntity.builder()
                .id(1L)
                .name("Test Provider")
                .email("test@provider.com")
                .phone("1234567890")
                .status(1)
                .build();

        domain = Provider.builder()
                .id(1L)
                .name("Test Provider")
                .email("test@provider.com")
                .phone("1234567890")
                .status(1)
                .build();
    }

    @Test
    void findAll_ShouldReturnPage() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Page<Provider> result = adapter.findAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(domain.getName(), result.getContent().get(0).getName());
        verify(repository).findAll(pageable);
    }

    @Test
    void findAllActive_ShouldReturnList() {
        when(repository.findAllActive()).thenReturn(List.of(entity));
        when(mapper.toDomainList(anyList())).thenReturn(List.of(domain));

        List<Provider> result = adapter.findAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository).findAllActive();
    }

    @Test
    void findById_ShouldReturnOptional() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Provider> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(domain.getName(), result.get().getName());
        verify(repository).findById(1L);
    }

    @Test
    void findAllById_ShouldReturnList() {
        List<Long> ids = Arrays.asList(1L);
        when(repository.findAllById(ids)).thenReturn(Arrays.asList(entity));
        when(mapper.toDomainList(anyList())).thenReturn(Arrays.asList(domain));

        List<Provider> result = adapter.findAllById(ids);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository).findAllById(ids);
    }

    @Test
    void save_ShouldReturnSavedProvider() {
        when(mapper.toEntity(domain)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domain);

        Provider result = adapter.save(domain);

        assertNotNull(result);
        assertEquals(domain.getName(), result.getName());
        verify(repository).save(entity);
    }

    @Test
    void deleteById_ShouldCallRepository() {
        doNothing().when(repository).softDeleteById(1L);

        adapter.deleteById(1L);

        verify(repository).softDeleteById(1L);
    }

    @Test
    void existsByEmail_ShouldReturnTrue() {
        when(repository.existsByEmail("test@provider.com")).thenReturn(true);

        boolean result = adapter.existsByEmail("test@provider.com");

        assertTrue(result);
        verify(repository).existsByEmail("test@provider.com");
    }

    @Test
    void existsByEmailAndIdNot_ShouldReturnFalse() {
        when(repository.existsByEmailAndIdNot("test@provider.com", 1L)).thenReturn(false);

        boolean result = adapter.existsByEmailAndIdNot("test@provider.com", 1L);

        assertFalse(result);
        verify(repository).existsByEmailAndIdNot("test@provider.com", 1L);
    }
}
