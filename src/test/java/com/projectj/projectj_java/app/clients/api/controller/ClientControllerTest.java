package com.projectj.projectj_java.app.clients.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projectj.projectj_java.app.clients.api.dto.response.ClientResponse;
import com.projectj.projectj_java.app.clients.api.mapper.ClientApiMapper;
import com.projectj.projectj_java.app.clients.application.usecase.ClientUseCase;
import com.projectj.projectj_java.app.clients.domain.model.Client;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientUseCase useCase;

    @MockBean
    private ClientApiMapper mapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should return 200 and paginated list of clients")
    @WithMockUser
    void getAll_ReturnsOk() throws Exception {
        ClientResponse response = new ClientResponse(1L, 10L, "John Doe", 
                "john@example.com", "12345678", "555-1234", "123 Main St", 1, null, null);
        Client client = Client.builder().id(1L).name("John Doe").build();
        when(useCase.getAll(PageRequest.of(0, 20, org.springframework.data.domain.Sort.by("id"))))
                .thenReturn(new PageImpl<>(List.of(client), PageRequest.of(0, 20), 1));
        when(mapper.toResponse(client)).thenReturn(response);

        mockMvc.perform(get("/api/v1/clients").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(useCase, times(1)).getAll(PageRequest.of(0, 20, org.springframework.data.domain.Sort.by("id")));
    }

    @Test
    @DisplayName("Should return 200 and active list of clients")
    @WithMockUser
    void getAllActive_ReturnsOk() throws Exception {
        ClientResponse response = new ClientResponse(1L, 10L, "John Doe",
                "john@example.com", "12345678", "555-1234", "123 Main St", 1, null, null);
        when(useCase.getAllActive()).thenReturn(Collections.singletonList(Client.builder().build()));
        when(mapper.toResponseList(anyList())).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/v1/clients/all").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(useCase, times(1)).getAllActive();
    }

    @Test
    @DisplayName("Should return 200 when getting client by ID")
    @WithMockUser
    void getById_ReturnsOk() throws Exception {
        ClientResponse response = new ClientResponse(1L, 10L, "John Doe",
                "john@example.com", "12345678", "555-1234", "123 Main St", 1, null, null);
        when(useCase.getById(1L)).thenReturn(Client.builder().build());
        when(mapper.toResponse(any(Client.class))).thenReturn(response);

        mockMvc.perform(get("/api/v1/clients/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase, times(1)).getById(1L);
    }

    @Test
    @DisplayName("Should return 201 when creating client")
    @WithMockUser
    void create_ReturnsCreated() throws Exception {
        String requestBody = """
            {
                "name": "Alice Brown",
                "email": "alice@example.com",
                "document": "11223344",
                "phone": "555-9999",
                "address": "789 Pine Ave",
                "temporaryPassword": "SecurePass123"
            }
            """;

        ClientResponse response = new ClientResponse(3L, 12L, "Alice Brown",
                "alice@example.com", "11223344", "555-9999", "789 Pine Ave", 1, null, null);

        when(mapper.toDomain(any(com.projectj.projectj_java.app.clients.api.dto.request.ClientRequest.class)))
                .thenReturn(Client.builder().build());
        when(useCase.create(any(Client.class), eq("SecurePass123"))).thenReturn(Client.builder().build());
        when(mapper.toResponse(any(Client.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Should return 200 when updating client")
    @WithMockUser
    void update_ReturnsOk() throws Exception {
        String requestBody = """
            {
                "name": "Alice Updated",
                "phone": "555-0000"
            }
            """;

        ClientResponse response = new ClientResponse(1L, 10L, "Alice Updated",
                "alice@example.com", "11223344", "555-0000", "789 Pine Ave", 1, null, null);

        when(mapper.toDomain(any(com.projectj.projectj_java.app.clients.api.dto.request.UpdateClientRequest.class)))
                .thenReturn(Client.builder().build());
        when(useCase.update(eq(1L), any(Client.class))).thenReturn(Client.builder().build());
        when(mapper.toResponse(any(Client.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/clients/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("Should return 200 when deleting client")
    @WithMockUser
    void delete_ReturnsOk() throws Exception {
        doNothing().when(useCase).delete(1L);

        mockMvc.perform(delete("/api/v1/clients/1")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase, times(1)).delete(1L);
    }

    @Test
    @DisplayName("Should return 200 when updating client status")
    @WithMockUser
    void updateStatus_ReturnsOk() throws Exception {
        ClientResponse response = new ClientResponse(1L, 10L, "John Doe",
                "john@example.com", "12345678", "555-1234", "123 Main St", 0, null, null);

        when(useCase.updateStatus(1L, 0)).thenReturn(Client.builder().build());
        when(mapper.toResponse(any(Client.class))).thenReturn(response);

        mockMvc.perform(patch("/api/v1/clients/1/status")
                .param("status", "0")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase, times(1)).updateStatus(1L, 0);
    }

    @Test
    @DisplayName("Should return 200 when getting client by email")
    @WithMockUser
    void getByEmail_ReturnsOk() throws Exception {
        ClientResponse response = new ClientResponse(1L, 10L, "John Doe",
                "john@example.com", "12345678", "555-1234", "123 Main St", 1, null, null);
        when(useCase.getByEmail("john@example.com")).thenReturn(Client.builder().build());
        when(mapper.toResponse(any(Client.class))).thenReturn(response);

        mockMvc.perform(get("/api/v1/clients/by-email")
                .param("email", "john@example.com")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("john@example.com"));

        verify(useCase, times(1)).getByEmail("john@example.com");
    }
}
