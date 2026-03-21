package com.projectj.projectj_java.app.categories.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.entity.CategoryJpaEntity;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.mapper.CategoryPersistenceMapper;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.repository.SpringDataCategoryRepository;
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
class CategoryRepositoryAdapterTest {

    @Mock
    private SpringDataCategoryRepository repository;

    @Mock
    private CategoryPersistenceMapper mapper;

    @InjectMocks
    private CategoryRepositoryAdapter adapter;

    private CategoryJpaEntity entity;
    private Category domain;

    @BeforeEach
    void setUp() {
        entity = new CategoryJpaEntity();
        entity.setId(1L);
        entity.setName("Test Category");

        domain = Category.builder()
                .id(1L)
                .name("Test Category")
                .build();
    }

    @Test
    void findAll_ShouldReturnList() {
        when(repository.findAll()).thenReturn(Arrays.asList(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Category> result = adapter.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(domain.getName(), result.get(0).getName());
        verify(repository).findAll();
    }

    @Test
    void findById_ShouldReturnOptional() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Category> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(domain.getName(), result.get().getName());
        verify(repository).findById(1L);
    }

    @Test
    void findAllById_ShouldReturnList() {
        List<Long> ids = Arrays.asList(1L);
        when(repository.findAllById(ids)).thenReturn(Arrays.asList(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Category> result = adapter.findAllById(ids);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository).findAllById(ids);
    }
}
