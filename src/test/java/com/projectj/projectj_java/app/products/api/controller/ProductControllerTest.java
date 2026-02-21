package com.projectj.projectj_java.app.products.api.controller;

import com.projectj.projectj_java.app.products.application.usecase.ListProductsUseCase;
import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ListProductsUseCase listProductsUseCase;

    @MockBean
    private com.projectj.projectj_java.app.products.api.mapper.ProductApiMapper productApiMapper;

    @Test
    @DisplayName("Should return 200 and list of products")
    void list_ReturnsOk() throws Exception {
        // Arrange
        ProductResponse response = ProductResponse.builder().id(1L).name("Test Product").build();
        when(listProductsUseCase.executeEnriched()).thenReturn(Collections.singletonList(response));

        // Act & Assert
        mockMvc.perform(get("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(listProductsUseCase, times(1)).executeEnriched();
    }
}
