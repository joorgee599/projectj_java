package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.api.dto.request.PermissionRequest;
import com.projectj.projectj_java.app.users.api.dto.response.PermissionResponse;
import com.projectj.projectj_java.app.users.api.mapper.PermissionApiMapper;
import com.projectj.projectj_java.app.users.application.usecase.PermissionUseCase;
import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PermissionController.class)
class PermissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PermissionUseCase useCase;
    @MockBean
    private PermissionApiMapper mapper;
    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAll_ShouldReturnOk() throws Exception {
        when(useCase.getAll()).thenReturn(List.of());
        when(mapper.toResponseList(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/permissions"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_ShouldReturnCreated() throws Exception {
        PermissionRequest request = new PermissionRequest("P1", "D1", "PRODUCTS");
        PermissionResponse response = new PermissionResponse(1L, "P1", "D1", "PRODUCTS");

        when(mapper.toDomain(any())).thenReturn(new Permission());
        when(useCase.create(any())).thenReturn(new Permission());
        when(mapper.toResponse(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/permissions")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("P1"));
    }
}
