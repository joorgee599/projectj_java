package com.projectj.projectj_java.app.providers.api.controller;

import com.projectj.projectj_java.app.providers.api.mapper.ProviderApiMapper;
import com.projectj.projectj_java.app.providers.api.dto.response.ProviderResponse;
import com.projectj.projectj_java.app.providers.application.usecase.ProviderUseCase;
import com.projectj.projectj_java.app.providers.domain.model.Provider;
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

@WebMvcTest(ProviderController.class)
class ProviderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProviderUseCase useCase;

    @MockBean
    private ProviderApiMapper mapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should return 200 and paginated list of providers")
    @org.springframework.security.test.context.support.WithMockUser
    void getAll_ReturnsOk() throws Exception {
        Provider provider = Provider.builder().id(1L).name("Test Provider").email("test@provider.com").status(1).build();
        ProviderResponse response = ProviderResponse.builder().id(1L).name("Test Provider").email("test@provider.com").status(1).build();
        when(useCase.getAll(PageRequest.of(0, 20, org.springframework.data.domain.Sort.by("id"))))
                .thenReturn(new PageImpl<>(List.of(provider), PageRequest.of(0, 20), 1));
        when(mapper.toResponse(provider)).thenReturn(response);

        mockMvc.perform(get("/api/v1/providers")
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
    @DisplayName("Should return 200 and active list of providers without pagination")
    @org.springframework.security.test.context.support.WithMockUser
    void getAllActive_ReturnsOk() throws Exception {
        ProviderResponse response = ProviderResponse.builder().id(1L).name("Test Provider").email("test@provider.com").status(1).build();
        when(useCase.getAllActive()).thenReturn(Collections.singletonList(Provider.builder().build()));
        when(mapper.toResponseList(anyList())).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/v1/providers/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(useCase, times(1)).getAllActive();
    }

    @Test
    @DisplayName("Should return 200 and provider by ID")
    @org.springframework.security.test.context.support.WithMockUser
    void getById_ReturnsOk() throws Exception {
        Provider provider = Provider.builder().id(1L).name("Test Provider").email("test@provider.com").build();
        ProviderResponse response = ProviderResponse.builder().id(1L).name("Test Provider").email("test@provider.com").build();
        
        when(useCase.getById(1L)).thenReturn(provider);
        when(mapper.toResponse(provider)).thenReturn(response);

        mockMvc.perform(get("/api/v1/providers/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).getById(1L);
    }

    @Test
    @DisplayName("Should return 201 when creating provider")
    @org.springframework.security.test.context.support.WithMockUser
    void create_ReturnsCreated() throws Exception {
        Provider provider = Provider.builder()
                .name("New Provider")
                .email("new@provider.com")
                .phone("1234567890")
                .build();
        
        ProviderResponse response = ProviderResponse.builder()
                .id(1L)
                .name("New Provider")
                .email("new@provider.com")
                .build();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.providers.api.dto.request.ProviderRequest.class))).thenReturn(provider);
        when(useCase.create(any(Provider.class))).thenReturn(provider);
        when(mapper.toResponse(provider)).thenReturn(response);

        mockMvc.perform(post("/api/v1/providers")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New Provider\",\"email\":\"new@provider.com\",\"phone\":\"1234567890\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).create(any(Provider.class));
    }

    @Test
    @DisplayName("Should return 200 when updating provider")
    @org.springframework.security.test.context.support.WithMockUser
    void update_ReturnsOk() throws Exception {
        Provider provider = Provider.builder()
                .id(1L)
                .name("Updated Provider")
                .email("updated@provider.com")
                .build();
        
        ProviderResponse response = ProviderResponse.builder()
                .id(1L)
                .name("Updated Provider")
                .email("updated@provider.com")
                .build();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.providers.api.dto.request.UpdateProviderRequest.class))).thenReturn(provider);
        when(useCase.update(eq(1L), any(Provider.class))).thenReturn(provider);
        when(mapper.toResponse(provider)).thenReturn(response);

        mockMvc.perform(put("/api/v1/providers/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Updated Provider\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Updated Provider"));

        verify(useCase, times(1)).update(eq(1L), any(Provider.class));
    }

    @Test
    @DisplayName("Should return 200 when deleting provider")
    @org.springframework.security.test.context.support.WithMockUser
    void delete_ReturnsOk() throws Exception {
        doNothing().when(useCase).delete(1L);

        mockMvc.perform(delete("/api/v1/providers/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase, times(1)).delete(1L);
    }

    @Test
    @DisplayName("Should return 200 when updating provider status")
    @org.springframework.security.test.context.support.WithMockUser
    void updateStatus_ReturnsOk() throws Exception {
        Provider provider = Provider.builder()
                .id(1L)
                .name("Test Provider")
                .status(0)
                .build();
        
        ProviderResponse response = ProviderResponse.builder()
                .id(1L)
                .name("Test Provider")
                .status(0)
                .build();

        when(useCase.updateStatus(1L, 0)).thenReturn(provider);
        when(mapper.toResponse(provider)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/providers/1/status")
                .with(csrf())
                .param("status", "0")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value(0));

        verify(useCase, times(1)).updateStatus(1L, 0);
    }
}
