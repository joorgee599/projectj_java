package com.projectj.projectj_java.app.products.api.controller;

import com.projectj.projectj_java.app.products.application.usecase.ProductUseCase;
import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.domain.model.Product;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductUseCase useCase;

    @MockBean
    private com.projectj.projectj_java.app.products.api.mapper.ProductApiMapper mapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should return 200 and paginated list of products")
    @org.springframework.security.test.context.support.WithMockUser
    void getAll_ReturnsOk() throws Exception {
        Product product = Product.builder().id(1L).name("Test Product").build();
        ProductResponse response = ProductResponse.builder().id(1L).name("Test Product").build();
        when(useCase.getAll(any(Pageable.class))).thenReturn(new PageImpl<>(Collections.singletonList(product)));
        when(mapper.toResponse(product)).thenReturn(response);

        mockMvc.perform(get("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(useCase, times(1)).getAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should return 200 and product by ID")
    @org.springframework.security.test.context.support.WithMockUser
    void getById_ReturnsOk() throws Exception {
        // Arrange
        Product product = Product.builder().id(1L).name("Test Product").build();
        ProductResponse response = ProductResponse.builder().id(1L).name("Test Product").build();
        
        when(useCase.getById(1L)).thenReturn(product);
        when(mapper.toResponse(product)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/v1/products/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).getById(1L);
    }

    @Test
    @DisplayName("Should return 201 when creating product without image")
    @org.springframework.security.test.context.support.WithMockUser
    void create_NoImage_ReturnsCreated() throws Exception {
        Product product = Product.builder()
                .name("New Product")
                .code("NP001")
                .price(new BigDecimal("100.00"))
                .build();

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("New Product")
                .code("NP001")
                .build();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.products.api.dto.request.ProductRequest.class))).thenReturn(product);
        when(useCase.create(any(Product.class))).thenReturn(product);
        when(mapper.toResponse(product)).thenReturn(response);

        mockMvc.perform(multipart("/api/v1/products")
                .with(csrf())
                .param("name", "New Product")
                .param("code", "NP001")
                .param("price", "100.00")
                .param("categoryId", "1")
                .param("brandId", "1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).create(any(Product.class));
        verify(useCase, never()).createWithImage(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should return 201 when creating product with image")
    @org.springframework.security.test.context.support.WithMockUser
    void create_WithImage_ReturnsCreated() throws Exception {
        Product product = Product.builder()
                .name("New Product")
                .code("NP001")
                .price(new BigDecimal("100.00"))
                .image("http://localhost/uploads/products/file.png")
                .build();

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("New Product")
                .image("http://localhost/uploads/products/file.png")
                .build();

        MockMultipartFile imageFile = new MockMultipartFile(
                "imageFile", "product.png", "image/png", "fake-image".getBytes()
        );

        when(mapper.toDomain(any(com.projectj.projectj_java.app.products.api.dto.request.ProductRequest.class))).thenReturn(product);
        when(useCase.createWithImage(any(Product.class), any(InputStream.class), any(), any())).thenReturn(product);
        when(mapper.toResponse(product)).thenReturn(response);

        mockMvc.perform(multipart("/api/v1/products")
                .file(imageFile)
                .with(csrf())
                .param("name", "New Product")
                .param("code", "NP001")
                .param("price", "100.00")
                .param("categoryId", "1")
                .param("brandId", "1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.image").value("http://localhost/uploads/products/file.png"));

        verify(useCase).createWithImage(any(Product.class), any(InputStream.class), any(), any());
        verify(useCase, never()).create(any(Product.class));
    }

    @Test
    @DisplayName("Should return 200 when updating product without image")
    @org.springframework.security.test.context.support.WithMockUser
    void update_NoImage_ReturnsOk() throws Exception {
        Product product = Product.builder().id(1L).name("Updated Product").build();
        ProductResponse response = ProductResponse.builder().id(1L).name("Updated Product").build();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.products.api.dto.request.UpdateProductRequest.class))).thenReturn(product);
        when(useCase.update(eq(1L), any(Product.class))).thenReturn(product);
        when(mapper.toResponse(product)).thenReturn(response);

        mockMvc.perform(multipart("/api/v1/products/1")
                .with(csrf())
                .param("name", "Updated Product")
                .with(request -> { request.setMethod("PUT"); return request; }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Updated Product"));

        verify(useCase, times(1)).update(eq(1L), any(Product.class));
        verify(useCase, never()).updateWithImage(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should return 200 when updating product with multipart image")
    @org.springframework.security.test.context.support.WithMockUser
    void updateMultipart_ReturnsOk() throws Exception {
        Product updated = Product.builder()
                .id(1L)
                .name("Updated Product")
                .image("http://localhost/uploads/products/new.png")
                .build();

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Updated Product")
                .image("http://localhost/uploads/products/new.png")
                .build();

        MockMultipartFile imageFile = new MockMultipartFile(
                "imageFile",
                "product.png",
                "image/png",
                "fake-image".getBytes()
        );

        when(mapper.toDomain(any(com.projectj.projectj_java.app.products.api.dto.request.UpdateProductRequest.class))).thenReturn(updated);
        when(useCase.updateWithImage(eq(1L), any(Product.class), any(InputStream.class), any(), any())).thenReturn(updated);
        when(mapper.toResponse(updated)).thenReturn(response);

        mockMvc.perform(multipart("/api/v1/products/1")
                .file(imageFile)
                .with(csrf())
                .param("name", "Updated Product")
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.image").value("http://localhost/uploads/products/new.png"));

        verify(useCase).updateWithImage(eq(1L), any(Product.class), any(InputStream.class), any(), any());
    }

    @Test
    @DisplayName("Should return 200 when deleting product")
    @org.springframework.security.test.context.support.WithMockUser
    void delete_ReturnsOk() throws Exception {
        doNothing().when(useCase).delete(1L);

        mockMvc.perform(delete("/api/v1/products/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase, times(1)).delete(1L);
    }

    @Test
    @DisplayName("Should return 200 when updating product status")
    @org.springframework.security.test.context.support.WithMockUser
    void updateStatus_ReturnsOk() throws Exception {
        // Arrange
        Product product = Product.builder()
                .id(1L)
                .name("Test Product")
                .status(0)
                .build();
        
        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Test Product")
                .status(0)
                .build();

        when(useCase.updateStatus(1L, 0)).thenReturn(product);
        when(mapper.toResponse(product)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(patch("/api/v1/products/1/status")
                .with(csrf())
                .param("status", "0")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value(0));

        verify(useCase, times(1)).updateStatus(1L, 0);
    }
}
