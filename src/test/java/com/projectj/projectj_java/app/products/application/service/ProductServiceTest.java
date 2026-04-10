package com.projectj.projectj_java.app.products.application.service;

import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import com.projectj.projectj_java.app.products.domain.port.out.ImageStoragePort;
import com.projectj.projectj_java.app.products.domain.port.out.ProductRepositoryPort;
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
import org.springframework.data.domain.Pageable;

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

    @Mock
    private ImageStoragePort imageStoragePort;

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
    @DisplayName("Should return paginated products enriched with category and brand names")
    void getAll_Paginated_Successful() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repositoryPort.findAll(pageable)).thenReturn(new PageImpl<>(Collections.singletonList(product1)));

        Map<Long, String> categories = new HashMap<>();
        categories.put(10L, "Electronics");

        Map<Long, String> brands = new HashMap<>();
        brands.put(20L, "Dell");

        when(categoryPort.getNamesById(anySet())).thenReturn(categories);
        when(brandPort.getNamesById(anySet())).thenReturn(brands);

        Page<Product> result = productService.getAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        Product enriched = result.getContent().get(0);
        assertEquals("Electronics", enriched.getCategoryName());
        assertEquals("Dell", enriched.getBrandName());
        assertEquals(5, enriched.getMinStock());
        assertEquals(50, enriched.getMaxStock());

        verify(repositoryPort, times(1)).findAll(pageable);
        verify(categoryPort, times(1)).getNamesById(anySet());
        verify(brandPort, times(1)).getNamesById(anySet());
    }

    @Test
    @DisplayName("Should return product by ID enriched with category and brand names")
    void getById_Successful() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(product1));
        when(categoryPort.getNamesById(anySet())).thenReturn(Map.of(10L, "Electronics"));
        when(brandPort.getNamesById(anySet())).thenReturn(Map.of(20L, "Dell"));

        Product result = productService.getById(1L);

        assertNotNull(result);
        assertEquals("Laptop", result.getName());
        assertEquals("Electronics", result.getCategoryName());
        assertEquals("Dell", result.getBrandName());
        verify(repositoryPort, times(1)).findById(1L);
        verify(categoryPort, times(1)).getNamesById(anySet());
        verify(brandPort, times(1)).getNamesById(anySet());
    }

    @Test
    @DisplayName("Should throw exception when product not found")
    void getById_NotFound() {
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> productService.getById(999L));
        verify(repositoryPort, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should create product with status=1 and stock=0 forced by service")
    void create_Successful() {
        Product newProduct = Product.builder()
                .name("Mouse")
                .code("MS001")
                .price(new BigDecimal("25.00"))
                .categoryId(10L)
                .brandId(20L)
                .build();

        when(repositoryPort.existsByCode("MS001")).thenReturn(false);
        when(repositoryPort.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.create(newProduct);

        assertNotNull(result);
        assertEquals(1, result.getStatus());
        assertEquals(0, result.getStock());
        verify(repositoryPort, times(1)).existsByCode("MS001");
        verify(repositoryPort, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when creating product with duplicate code")
    void create_DuplicateCode_ThrowsException() {
        Product newProduct = Product.builder()
                .name("Mouse")
                .code("MS001")
                .price(new BigDecimal("25.00"))
                .categoryId(10L)
                .brandId(20L)
                .build();

        when(repositoryPort.existsByCode("MS001")).thenReturn(true);

        assertThrows(Exception.class, () -> productService.create(newProduct));
        verify(repositoryPort, times(1)).existsByCode("MS001");
        verify(repositoryPort, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should update product successfully")
    void update_Successful() {
        Product updateData = Product.builder()
                .name("Updated Laptop")
                .price(new BigDecimal("1200.00"))
                .build();

        when(repositoryPort.findById(1L)).thenReturn(Optional.of(product1));
        when(repositoryPort.save(any(Product.class))).thenReturn(product1);

        Product result = productService.update(1L, updateData);

        assertNotNull(result);
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when updating product with duplicate code")
    void update_DuplicateCode_ThrowsException() {
        Product existingProduct = Product.builder()
                .id(1L)
                .code("EXISTING")
                .build();

        Product updateData = Product.builder()
                .code("DUPLICATE")
                .build();

        when(repositoryPort.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(repositoryPort.existsByCodeAndIdNot("DUPLICATE", 1L)).thenReturn(true);

        assertThrows(Exception.class, () -> productService.update(1L, updateData));
        verify(repositoryPort, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should delete product successfully")
    void delete_Successful() {
        when(repositoryPort.findById(1L)).thenReturn(Optional.of(product1));
        doNothing().when(repositoryPort).deleteById(1L);

        productService.delete(1L);

        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent product")
    void delete_NotFound_ThrowsException() {
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> productService.delete(999L));
        verify(repositoryPort, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should update product status successfully")
    void updateStatus_Successful() {
        Product productToUpdate = Product.builder()
                .id(1L)
                .name("Laptop")
                .categoryId(10L)
                .brandId(20L)
                .price(new BigDecimal("1000.00"))
                .status(1)
                .build();

        when(repositoryPort.findById(1L)).thenReturn(Optional.of(productToUpdate));
        when(repositoryPort.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.updateStatus(1L, 0);

        assertNotNull(result);
        assertEquals(0, result.getStatus());
        verify(repositoryPort, times(1)).findById(1L);
        verify(repositoryPort, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when updating status of non-existent product")
    void updateStatus_NotFound() {
        when(repositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> productService.updateStatus(999L, 0));
        verify(repositoryPort, times(1)).findById(999L);
        verify(repositoryPort, never()).save(any(Product.class));
    }
}

    