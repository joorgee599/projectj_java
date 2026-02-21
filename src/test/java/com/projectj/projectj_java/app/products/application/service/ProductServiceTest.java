package com.projectj.projectj_java.app.products.application.service;

import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import com.projectj.projectj_java.app.products.domain.port.out.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepositoryPort repositoryPort;

    @Mock
    private CategoryPort categoryPort;

    @Mock
    private BrandPort brandPort;

    @InjectMocks
    private ProductService productService;

    private Product product1;

    @BeforeEach
    void setUp() {
        product1 = Product.builder()
                .id(1L)
                .name("Laptop")
                .categoryId(10L)
                .brandId(20L)
                .price(new BigDecimal("1000.00"))
                .build();
    }

    @Test
    @DisplayName("Should return list of products from repository")
    void execute_Successful() {
        // Arrange
        when(repositoryPort.findAll()).thenReturn(Collections.singletonList(product1));

        // Act
        List<Product> result = productService.execute();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repositoryPort, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return enriched products with category and brand names")
    void executeEnriched_Successful() {
        // Arrange
        when(repositoryPort.findAll()).thenReturn(Collections.singletonList(product1));
        
        Map<Long, String> categories = new HashMap<>();
        categories.put(10L, "Electronics");
        
        Map<Long, String> brands = new HashMap<>();
        brands.put(20L, "Dell");

        when(categoryPort.obtenerNombresPorIds(anySet())).thenReturn(categories);
        when(brandPort.obtenerNombresPorIds(anySet())).thenReturn(brands);

        // Act
        List<ProductResponse> result = productService.executeEnriched();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        ProductResponse enriched = result.get(0);
        assertEquals("Electronics", enriched.categoryName());
        assertEquals("Dell", enriched.brandName());
        
        verify(repositoryPort, times(1)).findAll();
        verify(categoryPort, times(1)).obtenerNombresPorIds(anySet());
        verify(brandPort, times(1)).obtenerNombresPorIds(anySet());
    }
}
