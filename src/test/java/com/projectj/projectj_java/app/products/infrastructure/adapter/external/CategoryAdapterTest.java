package com.projectj.projectj_java.app.products.infrastructure.adapter.external;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.domain.port.out.CategoryRepositoryPort;
import com.projectj.projectj_java.app.products.infrastructure.external.adapter.CategoryAdapter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryAdapterTest {

    @Mock
    private CategoryRepositoryPort categoryRepositoryPort;

    @InjectMocks
    private CategoryAdapter categoryAdapter;

    @Test
    @DisplayName("Should return map of id -> name for given ids")
    void getNamesById_ReturnsMap() {
        Category cat1 = Category.builder().id(10L).name("Electronics").build();
        Category cat2 = Category.builder().id(20L).name("Clothing").build();

        when(categoryRepositoryPort.findAllById(anyList())).thenReturn(List.of(cat1, cat2));

        Map<Long, String> result = categoryAdapter.getNamesById(Set.of(10L, 20L));

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Electronics", result.get(10L));
        assertEquals("Clothing", result.get(20L));
        verify(categoryRepositoryPort, times(1)).findAllById(anyList());
    }

    @Test
    @DisplayName("Should return empty map when no ids found")
    void getNamesById_EmptyResult() {
        when(categoryRepositoryPort.findAllById(anyList())).thenReturn(List.of());

        Map<Long, String> result = categoryAdapter.getNamesById(Set.of(99L));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
