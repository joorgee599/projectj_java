package com.projectj.projectj_java.app.categories.api.controller;

import com.projectj.projectj_java.app.categories.api.mapper.CategoryApiMapper;
import com.projectj.projectj_java.app.categories.api.dto.response.CategoryResponse;
import com.projectj.projectj_java.app.categories.application.usecase.CategoryUseCase;
import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoryUseCase useCase;

    @MockBean
    private CategoryApiMapper mapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should return 200 and paginated list of categories")
    @org.springframework.security.test.context.support.WithMockUser
    void getAll_ReturnsOk() throws Exception {
        Category category = Category.builder().id(1L).name("Test Category").build();
        when(useCase.getAll(PageRequest.of(0, 20, org.springframework.data.domain.Sort.by("id"))))
                .thenReturn(new PageImpl<>(List.of(category), PageRequest.of(0, 20), 1));
        when(mapper.toResponse(category)).thenReturn(CategoryResponse.builder().id(1L).name("Test Category").build());

        mockMvc.perform(get("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));

        verify(useCase, times(1)).getAll(PageRequest.of(0, 20, org.springframework.data.domain.Sort.by("id")));
    }

    @Test
    @DisplayName("Should return 200 and active list of categories without pagination")
    @org.springframework.security.test.context.support.WithMockUser
    void getAllActive_ReturnsOk() throws Exception {
        CategoryResponse response = CategoryResponse.builder().id(1L).name("Test Category").build();
        when(useCase.getAllActive()).thenReturn(Collections.singletonList(Category.builder().build()));
        when(mapper.toResponseList(anyList())).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/v1/categories/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(useCase, times(1)).getAllActive();
    }

    @Test
    @DisplayName("Should return 200 and category by ID")
    @org.springframework.security.test.context.support.WithMockUser
    void getById_ReturnsOk() throws Exception {
        Category category = Category.builder().id(1L).name("Test Category").build();
        CategoryResponse response = CategoryResponse.builder().id(1L).name("Test Category").build();
        
        when(useCase.getById(1L)).thenReturn(category);
        when(mapper.toResponse(category)).thenReturn(response);

        mockMvc.perform(get("/api/v1/categories/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).getById(1L);
    }

    @Test
    @DisplayName("Should return 201 when creating category")
    @org.springframework.security.test.context.support.WithMockUser
    void create_ReturnsCreated() throws Exception {
        Category category = Category.builder()
                .name("New Category")
                .build();
        
        CategoryResponse response = CategoryResponse.builder()
                .id(1L)
                .name("New Category")
                .build();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.categories.api.dto.request.CategoryRequest.class))).thenReturn(category);
        when(useCase.create(any(Category.class))).thenReturn(category);
        when(mapper.toResponse(category)).thenReturn(response);

        mockMvc.perform(post("/api/v1/categories")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New Category\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).create(any(Category.class));
    }

    @Test
    @DisplayName("Should return 200 when updating category")
    @org.springframework.security.test.context.support.WithMockUser
    void update_ReturnsOk() throws Exception {
        Category category = Category.builder()
                .id(1L)
                .name("Updated Category")
                .build();
        
        CategoryResponse response = CategoryResponse.builder()
                .id(1L)
                .name("Updated Category")
                .build();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.categories.api.dto.request.UpdateCategoryRequest.class))).thenReturn(category);
        when(useCase.update(eq(1L), any(Category.class))).thenReturn(category);
        when(mapper.toResponse(category)).thenReturn(response);

        mockMvc.perform(put("/api/v1/categories/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated Category\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Updated Category"));

        verify(useCase, times(1)).update(eq(1L), any(Category.class));
    }

    @Test
    @DisplayName("Should return 200 when deleting category")
    @org.springframework.security.test.context.support.WithMockUser
    void delete_ReturnsOk() throws Exception {
        doNothing().when(useCase).delete(1L);

        mockMvc.perform(delete("/api/v1/categories/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase, times(1)).delete(1L);
    }

    @Test
    @DisplayName("Should return 200 when updating category status")
    @org.springframework.security.test.context.support.WithMockUser
    void updateStatus_ReturnsOk() throws Exception {
        Category category = Category.builder()
                .id(1L)
                .name("Test Category")
                .status(0)
                .build();
        
        CategoryResponse response = CategoryResponse.builder()
                .id(1L)
                .name("Test Category")
                .status(0)
                .build();

        when(useCase.updateStatus(1L, 0)).thenReturn(category);
        when(mapper.toResponse(category)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/categories/1/status")
                .with(csrf())
                .param("status", "0")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value(0));

        verify(useCase, times(1)).updateStatus(1L, 0);
    }
}
