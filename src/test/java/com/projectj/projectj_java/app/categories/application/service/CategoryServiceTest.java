package com.projectj.projectj_java.app.categories.application.service;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.domain.port.out.CategoryRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
class CategoryServiceTest {

    @Mock
    private CategoryRepositoryPort repositoryPort;

    @InjectMocks
    private CategoryService categoryService;

    private Category category1;

    @BeforeEach
    void setUp() {
        category1 = Category.builder()
                .id(1L)
                .name("Electronics")
                .build();
    }

    @Test
    @DisplayName("Should return all categories")
    void execute_Successful() {
        when(repositoryPort.findAll()).thenReturn(Arrays.asList(category1));
        
        List<Category> result = categoryService.execute();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repositoryPort, times(1)).findAll();
    }

    @Test
    @DisplayName("Should find category by ID")
    void executeById_Successful() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(category1));
        
        Optional<Category> result = categoryService.executeById(1L);
        
        assertTrue(result.isPresent());
        assertEquals("Electronics", result.get().getName());
    }
}
