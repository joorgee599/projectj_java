package com.projectj.projectj_java.app.categories.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.adapter.outbound.CategoryRepositoryAdapter;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.entity.CategoryJpaEntity;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.mapper.CategoryPersistenceMapper;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.repository.SpringDataCategoryRepository;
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
    void findAll_ShouldReturnPage() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
        when(mapper.toDomain(entity)).thenReturn(domain);

        Page<Category> result = adapter.findAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(domain.getName(), result.getContent().get(0).getName());
        verify(repository).findAll(pageable);
    }

    @Test
    void findAllActive_ShouldReturnList() {
        when(repository.findAllActive()).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Category> result = adapter.findAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(domain.getName(), result.get(0).getName());
        verify(repository).findAllActive();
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

    @Test
    void existsByName_ShouldReturnTrue() {
        when(repository.existsByName("Test Category")).thenReturn(true);

        assertTrue(adapter.existsByName("Test Category"));
        verify(repository).existsByName("Test Category");
    }

    @Test
    void existsByNameAndIdNot_ShouldReturnFalse() {
        when(repository.existsByNameAndIdNot("Other Category", 1L)).thenReturn(false);

        assertFalse(adapter.existsByNameAndIdNot("Other Category", 1L));
        verify(repository).existsByNameAndIdNot("Other Category", 1L);
    }

    @Test
    void deleteById_ShouldSoftDelete() {
        doNothing().when(repository).softDeleteById(1L);

        adapter.deleteById(1L);

        verify(repository).softDeleteById(1L);
    }
}
