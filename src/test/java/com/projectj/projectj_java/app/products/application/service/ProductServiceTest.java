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
                .minStock(5)
                .maxStock(50)
                .build();
    }

    @Test
    @DisplayName("Should return list of products from repository")
    void getAll_Successful() {
        // Arrange
        when(repositoryPort.findAll()).thenReturn(Collections.singletonList(product1));

        // Act
        List<Product> result = productService.getAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repositoryPort, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return enriched products with category and brand names")
    void getAllEnriched_Successful() {
        // Arrange
        when(repositoryPort.findAll()).thenReturn(Collections.singletonList(product1));
        
        Map<Long, String> categories = new HashMap<>();
        categories.put(10L, "Electronics");
        
        Map<Long, String> brands = new HashMap<>();
        brands.put(20L, "Dell");

        when(categoryPort.obtenerNombresPorIds(anySet())).thenReturn(categories);
        when(brandPort.obtenerNombresPorIds(anySet())).thenReturn(brands);

        // Act
        List<ProductResponse> result = productService.getAllEnriched();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        ProductResponse enriched = result.get(0);
        assertEquals("Electronics", enriched.categoryName());
        assertEquals("Dell", enriched.brandName());
        assertEquals(5, enriched.minStock());
        assertEquals(50, enriched.maxStock());
        
        verify(repositoryPort, times(1)).findAll();
        verify(categoryPort, times(1)).obtenerNombresPorIds(anySet());
        verify(brandPort, times(1)).obtenerNombresPorIds(anySet());
    }

    @Test
    @DisplayName("Should return product by ID")
    void getById_Successful() {
        // Arrange
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(product1));

        // Act
        Product result = productService.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Laptop", result.getName());
        verify(repositoryPort, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when product not found")
    void getById_NotFound() {
        // Arrange
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> productService.getById(999L));
        verify(repositoryPort, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create product successfully")
    void create_Successful() {
        // Arrange
        Product newProduct = Product.builder()
                .name("Mouse")
                .code("MS001")
                .price(new BigDecimal("25.00"))
                .categoryId(10L)
                .brandId(20L)
                .build();
        
        when(repositoryPort.existsByCode("MS001")).thenReturn(false);
        when(repositoryPort.save(any(Product.class))).thenReturn(newProduct);

        // Act
        Product result = productService.create(newProduct);

        // Assert
        assertNotNull(result);
        verify(repositoryPort, times(1)).existsByCode("MS001");
        verify(repositoryPort, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should update product successfully")
    void update_Successful() {
        // Arrange
        Product updateData = Product.builder()
                .name("Updated Laptop")
                .price(new BigDecimal("1200.00"))
                .build();
        
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(product1));
        when(repositoryPort.save(any(Product.class))).thenReturn(product1);

        // Act
        Product result = productService.update(1L, updateData);

        // Assert
        assertNotNull(result);
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should delete product successfully")
    void delete_Successful() {
        // Arrange
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(product1));
        doNothing().when(repositoryPort).deleteById(1L);

        // Act
        productService.delete(1L);

        // Assert
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should update product status successfully")
    void updateStatus_Successful() {
        // Arrange
        Product productToUpdate = Product.builder()
                .id(1L)
                .name("Laptop")
                .categoryId(10L)
                .brandId(20L)
                .price(new BigDecimal("1000.00"))
                .status(1)
                .build();
        
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(productToUpdate));
        when(repositoryPort.save(any(Product.class))).thenAnswer(invocation -> {
            Product saved = invocation.getArgument(0);
            return saved;
        });

        // Act
        Product result = productService.updateStatus(1L, 0);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getStatus());
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when updating status of non-existent product")
    void updateStatus_NotFound() {
        // Arrange
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(Exception.class, () -> productService.updateStatus(999L, 0));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).save(any(Product.class));
    }
}
