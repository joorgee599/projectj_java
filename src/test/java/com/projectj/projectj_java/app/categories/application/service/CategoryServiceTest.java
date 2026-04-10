package com.projectj.projectj_java.app.categories.application.service;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.domain.port.out.CategoryRepositoryPort;
import com.projectj.projectj_java.app.categories.domain.exception.CategoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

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
    @DisplayName("Should return paginated categories")
    void getAll_Successful() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repositoryPort.findAll(pageable)).thenReturn(new PageImpl<>(List.of(category1), pageable, 1));

        Page<Category> result = categoryService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Electronics", result.getContent().get(0).getName());
        verify(repositoryPort, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should return active categories without pagination")
    void getAllActive_Successful() {
        when(repositoryPort.findAllActive()).thenReturn(List.of(category1));

        List<Category> result = categoryService.getAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Electronics", result.get(0).getName());
        verify(repositoryPort, times(1)).findAllActive();
    }

    @Test
    @DisplayName("Should find category by ID")
    void getById_Successful() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(category1));
        
        Category result = categoryService.getById(1L);
        
        assertNotNull(result);
        assertEquals("Electronics", result.getName());
        verify(repositoryPort, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when brand not found")
    void getById_NotFound() {
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(CategoryException.class, () -> categoryService.getById(999L));
        verify(repositoryPort, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create category successfully with default status 1")
    void create_Successful() {
        Category newCategory = Category.builder()
                .name("Home & Garden")
                .description("Products for home")
                .build();

        when(repositoryPort.existsByName("Home & Garden")).thenReturn(false);
        when(repositoryPort.save(any(Category.class))).thenReturn(newCategory);

        Category result = categoryService.create(newCategory);

        assertNotNull(result);
        assertEquals(1, newCategory.getStatus());
        verify(repositoryPort).existsByName("Home & Garden");
        verify(repositoryPort).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw exception when creating category with duplicate name")
    void create_DuplicateName_ThrowsException() {
        when(repositoryPort.existsByName("Electronics")).thenReturn(true);

        CategoryException ex = assertThrows(CategoryException.class, () -> categoryService.create(category1));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(repositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should update category successfully")
    void update_Successful() {
        Category updateData = Category.builder()
                .name("Updated Electronics")
                .description("Updated description")
                .build();

        when(repositoryPort.findById(1L)).thenReturn(Optional.of(category1));
        when(repositoryPort.existsByNameAndIdNot("Updated Electronics", 1L)).thenReturn(false);
        when(repositoryPort.save(any(Category.class))).thenReturn(category1);

        Category result = categoryService.update(1L, updateData);

        assertNotNull(result);
        verify(repositoryPort).findById(1L);
        verify(repositoryPort).existsByNameAndIdNot("Updated Electronics", 1L);
        verify(repositoryPort).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw exception when updating to duplicate name")
    void update_DuplicateName_ThrowsException() {
        Category updateData = Category.builder().name("Clothing").build();

        when(repositoryPort.findById(1L)).thenReturn(Optional.of(category1));
        when(repositoryPort.existsByNameAndIdNot("Clothing", 1L)).thenReturn(true);

        CategoryException ex = assertThrows(CategoryException.class, () -> categoryService.update(1L, updateData));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(repositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent category")
    void update_NotFound() {
        Category updateData = Category.builder()
                .name("Updated")
                .build();

        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(CategoryException.class, () -> categoryService.update(999L, updateData));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Should delete category successfully")
    void delete_Successful() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(category1));
        doNothing().when(repositoryPort).deleteById(1L);

        categoryService.delete(1L);

        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent category")
    void delete_NotFound() {
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(CategoryException.class, () -> categoryService.delete(999L));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should get categories by IDs")
    void getAllByIds_Successful() {
        List<Long> ids = Arrays.asList(1L, 2L);
        when(repositoryPort.findAllById(ids)).thenReturn(Arrays.asList(category1));

        List<Category> result = categoryService.getAllByIds(ids);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repositoryPort, times(1)).findAllById(ids);
    }

    @Test
    @DisplayName("Should update category status successfully")
    void updateStatus_Successful() {
        // Arrange
        Category categoryToUpdate = Category.builder()
                .id(1L)
                .name("Test Category")
                .status(1)
                .build();
        
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(categoryToUpdate));
        when(repositoryPort.save(any(Category.class))).thenAnswer(invocation -> {
            Category saved = invocation.getArgument(0);
            return saved;
        });

        // Act
        Category result = categoryService.updateStatus(1L, 0);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getStatus());
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw exception when updating status of non-existent category")
    void updateStatus_NotFound() {
        // Arrange
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CategoryException.class, () -> categoryService.updateStatus(999L, 0));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).save(any(Category.class));
    }
}
