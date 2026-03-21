package com.projectj.projectj_java.app.brands.api.controller;

import com.projectj.projectj_java.app.brands.api.mapper.BrandApiMapper;
import com.projectj.projectj_java.app.brands.api.dto.response.BrandResponse;
import com.projectj.projectj_java.app.brands.application.usecase.BrandUseCase;
import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(BrandController.class)
class BrandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BrandUseCase useCase;

    @MockBean
    private BrandApiMapper mapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should return 200 and list of brands")
    @org.springframework.security.test.context.support.WithMockUser
    void getAll_ReturnsOk() throws Exception {
        BrandResponse response = BrandResponse.builder().id(1L).name("Test Brand").build();
        when(useCase.getAll()).thenReturn(Collections.singletonList(Brand.builder().build()));
        when(mapper.toResponseList(anyList())).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/v1/brands")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(useCase, times(1)).getAll();
    }

    @Test
    @DisplayName("Should return 200 and brand by ID")
    @org.springframework.security.test.context.support.WithMockUser
    void getById_ReturnsOk() throws Exception {
        Brand brand = Brand.builder().id(1L).name("Test Brand").build();
        BrandResponse response = BrandResponse.builder().id(1L).name("Test Brand").build();
        
        when(useCase.getById(1L)).thenReturn(brand);
        when(mapper.toResponse(brand)).thenReturn(response);

        mockMvc.perform(get("/api/v1/brands/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).getById(1L);
    }

    @Test
    @DisplayName("Should return 201 when creating brand")
    @org.springframework.security.test.context.support.WithMockUser
    void create_ReturnsCreated() throws Exception {
        Brand brand = Brand.builder()
                .name("New Brand")
                .build();
        
        BrandResponse response = BrandResponse.builder()
                .id(1L)
                .name("New Brand")
                .build();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.brands.api.dto.request.BrandRequest.class))).thenReturn(brand);
        when(useCase.create(any(Brand.class))).thenReturn(brand);
        when(mapper.toResponse(brand)).thenReturn(response);

        mockMvc.perform(post("/api/v1/brands")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New Brand\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).create(any(Brand.class));
    }

    @Test
    @DisplayName("Should return 200 when updating brand")
    @org.springframework.security.test.context.support.WithMockUser
    void update_ReturnsOk() throws Exception {
        Brand brand = Brand.builder()
                .id(1L)
                .name("Updated Brand")
                .build();
        
        BrandResponse response = BrandResponse.builder()
                .id(1L)
                .name("Updated Brand")
                .build();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.brands.api.dto.request.UpdateBrandRequest.class))).thenReturn(brand);
        when(useCase.update(eq(1L), any(Brand.class))).thenReturn(brand);
        when(mapper.toResponse(brand)).thenReturn(response);

        mockMvc.perform(put("/api/v1/brands/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated Brand\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Updated Brand"));

        verify(useCase, times(1)).update(eq(1L), any(Brand.class));
    }

    @Test
    @DisplayName("Should return 200 when deleting brand")
    @org.springframework.security.test.context.support.WithMockUser
    void delete_ReturnsOk() throws Exception {
        doNothing().when(useCase).delete(1L);

        mockMvc.perform(delete("/api/v1/brands/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase, times(1)).delete(1L);
    }

    @Test
    @DisplayName("Should return 200 when updating brand status")
    @org.springframework.security.test.context.support.WithMockUser
    void updateStatus_ReturnsOk() throws Exception {
        Brand brand = Brand.builder()
                .id(1L)
                .name("Test Brand")
                .status(0)
                .build();
        
        BrandResponse response = BrandResponse.builder()
                .id(1L)
                .name("Test Brand")
                .status(0)
                .build();

        when(useCase.updateStatus(1L, 0)).thenReturn(brand);
        when(mapper.toResponse(brand)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/brands/1/status")
                .with(csrf())
                .param("status", "0")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value(0));

        verify(useCase, times(1)).updateStatus(1L, 0);
    }
}
