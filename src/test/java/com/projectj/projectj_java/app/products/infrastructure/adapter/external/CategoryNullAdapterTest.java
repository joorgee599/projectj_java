package com.projectj.projectj_java.app.products.infrastructure.adapter.external;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.projectj.projectj_java.app.products.infrastructure.external.adapter.CategoryNullAdapter;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CategoryNullAdapterTest {

    private final CategoryNullAdapter adapter = new CategoryNullAdapter();

    @Test
    @DisplayName("Should always return empty map regardless of input")
    void getNamesById_ReturnsEmptyMap() {
        Map<Long, String> result = adapter.getNamesById(Set.of(1L, 2L, 3L));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return empty map for empty input set")
    void getNamesById_EmptyInput_ReturnsEmptyMap() {
        Map<Long, String> result = adapter.getNamesById(Set.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
