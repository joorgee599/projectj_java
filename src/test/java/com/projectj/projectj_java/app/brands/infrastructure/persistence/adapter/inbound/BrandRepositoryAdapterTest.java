package com.projectj.projectj_java.app.brands.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.entity.BrandJpaEntity;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.mapper.BrandPersistenceMapper;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.repository.SpringDataBrandRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BrandRepositoryAdapterTest {

    @Mock
    private SpringDataBrandRepository repository;

    @Mock
    private BrandPersistenceMapper mapper;

    @InjectMocks
    private BrandRepositoryAdapter adapter;

    private BrandJpaEntity entity;
    private Brand domain;

    @BeforeEach
    void setUp() {
        entity = new BrandJpaEntity();
        entity.setId(1L);
        entity.setName("Test Brand");

        domain = Brand.builder()
                .id(1L)
                .name("Test Brand")
                .build();
    }

    @Test
    void findAll_ShouldReturnList() {
        when(repository.findAll()).thenReturn(Arrays.asList(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Brand> result = adapter.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(domain.getName(), result.get(0).getName());
        verify(repository).findAll();
    }

    @Test
    void findById_ShouldReturnOptional() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Brand> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(domain.getName(), result.get().getName());
        verify(repository).findById(1L);
    }

    @Test
    void findAllById_ShouldReturnList() {
        List<Long> ids = Arrays.asList(1L);
        when(repository.findAllById(ids)).thenReturn(Arrays.asList(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Brand> result = adapter.findAllById(ids);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository).findAllById(ids);
    }
}
