package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.api.dto.request.RoleRequest;
import com.projectj.projectj_java.app.users.api.dto.response.RoleResponse;
import com.projectj.projectj_java.app.users.api.mapper.RoleApiMapper;
import com.projectj.projectj_java.app.users.application.usecase.RoleUseCase;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoleController.class)
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RoleUseCase useCase;
    @MockBean
    private RoleApiMapper mapper;
    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAll_Paginated_ShouldReturnOk() throws Exception {
        PageRequest pageable = PageRequest.of(0, 20, Sort.by("id"));
        when(useCase.getAll(any())).thenReturn(new PageImpl<>(List.of(new Role()), pageable, 1));
        when(mapper.toResponse(any())).thenReturn(new RoleResponse(1L, "ADMIN", "D1", new HashSet<>()));

        mockMvc.perform(get("/api/v1/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAll_Unpaged_ShouldReturnOk() throws Exception {
        when(useCase.getAll()).thenReturn(List.of());
        when(mapper.toResponseList(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/roles/all"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_ShouldReturnCreated() throws Exception {
        RoleRequest request = new RoleRequest("ADMIN", "D1", new HashSet<>());
        RoleResponse response = new RoleResponse(1L, "ADMIN", "D1", new HashSet<>());

        when(mapper.toDomain(any())).thenReturn(new Role());
        when(useCase.create(any())).thenReturn(new Role());
        when(mapper.toResponse(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/roles")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }
}
