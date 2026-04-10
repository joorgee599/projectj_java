package com.projectj.projectj_java.app.brands.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.adapter.outbound.BrandRepositoryAdapter;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.entity.BrandJpaEntity;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.mapper.BrandPersistenceMapper;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.repository.SpringDataBrandRepository;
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
    void findAll_ShouldReturnPage() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Page<Brand> result = adapter.findAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(domain.getName(), result.getContent().get(0).getName());
        verify(repository).findAll(pageable);
    }

    @Test
    void findAllActive_ShouldReturnList() {
        when(repository.findAllActive()).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Brand> result = adapter.findAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(domain.getName(), result.get(0).getName());
        verify(repository).findAllActive();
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

    @Test
    void existsByName_ShouldReturnTrue() {
        when(repository.existsByName("Test Brand")).thenReturn(true);

        assertTrue(adapter.existsByName("Test Brand"));
        verify(repository).existsByName("Test Brand");
    }

    @Test
    void existsByNameAndIdNot_ShouldReturnFalse() {
        when(repository.existsByNameAndIdNot("Other Brand", 1L)).thenReturn(false);

        assertFalse(adapter.existsByNameAndIdNot("Other Brand", 1L));
        verify(repository).existsByNameAndIdNot("Other Brand", 1L);
    }

    @Test
    void deleteById_ShouldSoftDelete() {
        doNothing().when(repository).softDeleteById(1L);

        adapter.deleteById(1L);

        verify(repository).softDeleteById(1L);
    }
}
