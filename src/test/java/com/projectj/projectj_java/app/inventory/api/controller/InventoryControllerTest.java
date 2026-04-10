package com.projectj.projectj_java.app.inventory.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projectj.projectj_java.app.inventory.api.dto.response.InventoryDetailResponse;
import com.projectj.projectj_java.app.inventory.api.dto.response.InventoryResponse;
import com.projectj.projectj_java.app.inventory.api.mapper.InventoryApiMapper;
import com.projectj.projectj_java.app.inventory.application.usecase.InventoryUseCase;
import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryStatus;
import com.projectj.projectj_java.app.inventory.domain.model.MovementType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryUseCase useCase;

    @MockBean
    private InventoryApiMapper mapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    private InventoryResponse buildResponse() {
        return InventoryResponse.builder()
                .id(1L).userId(1L).document("INV-001")
                .status(InventoryStatus.DRAFT)
                .details(List.of(InventoryDetailResponse.builder()
                        .id(1L).inventoryId(1L).productId(10L)
                        .type(MovementType.ENTRADA).quantity(5).build()))
                .build();
    }

    @Test
    @DisplayName("Should return 200 and paginated list of inventories")
    @WithMockUser
    void getAll_ReturnsOk() throws Exception {
        Inventory domain = Inventory.builder().id(1L).build();
        InventoryResponse response = buildResponse();
        Page<Inventory> invPage = new PageImpl<>(List.of(domain), PageRequest.of(0, 20), 1);

        when(useCase.getAll(any(Pageable.class))).thenReturn(invPage);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(get("/api/v1/inventories").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.page").value(0));

        verify(useCase).getAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should return 200 and full unpaged list from /all")
    @WithMockUser
    void getAllUnpaged_ReturnsOk() throws Exception {
        Inventory domain = Inventory.builder().id(1L).build();
        InventoryResponse response = buildResponse();

        when(useCase.getAll()).thenReturn(Collections.singletonList(domain));
        when(mapper.toResponseList(anyList())).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/v1/inventories/all").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(useCase).getAll();
    }

    @Test
    @DisplayName("Should return 200 and inventory by ID")
    @WithMockUser
    void getById_ReturnsOk() throws Exception {
        Inventory domain = Inventory.builder().id(1L).build();
        InventoryResponse response = buildResponse();

        when(useCase.getById(1L)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(get("/api/v1/inventories/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase).getById(1L);
    }

    @Test
    @DisplayName("Should return 201 when creating inventory")
    @WithMockUser
    void create_ReturnsCreated() throws Exception {
        Inventory domain = Inventory.builder().id(1L).build();
        InventoryResponse response = buildResponse();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.inventory.api.dto.request.CreateInventoryRequest.class))).thenReturn(domain);
        when(useCase.create(any(Inventory.class))).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        String body = """
                {
                  "userId": 1,
                  "document": "INV-001",
                  "details": [{"productId": 10, "type": "ENTRADA", "quantity": 5}]
                }""";

        mockMvc.perform(post("/api/v1/inventories")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase).create(any(Inventory.class));
    }

    @Test
    @DisplayName("Should return 200 when updating inventory")
    @WithMockUser
    void update_ReturnsOk() throws Exception {
        Inventory domain = Inventory.builder().id(1L).build();
        InventoryResponse response = buildResponse();

        when(mapper.toDomain(any(com.projectj.projectj_java.app.inventory.api.dto.request.UpdateInventoryRequest.class))).thenReturn(domain);
        when(useCase.update(eq(1L), any(Inventory.class))).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        String body = "{\"description\":\"Updated\"}";

        mockMvc.perform(put("/api/v1/inventories/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase).update(eq(1L), any(Inventory.class));
    }

    @Test
    @DisplayName("Should return 200 when deleting inventory")
    @WithMockUser
    void delete_ReturnsOk() throws Exception {
        doNothing().when(useCase).delete(1L);

        mockMvc.perform(delete("/api/v1/inventories/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase).delete(1L);
    }

    @Test
    @DisplayName("Should return 200 when confirming inventory")
    @WithMockUser
    void confirm_ReturnsOk() throws Exception {
        Inventory domain = Inventory.builder().id(1L).status(InventoryStatus.CONFIRMED).build();
        InventoryResponse response = InventoryResponse.builder().id(1L).status(InventoryStatus.CONFIRMED).build();

        when(useCase.confirm(1L)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/inventories/1/confirm").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));

        verify(useCase).confirm(1L);
    }

    @Test
    @DisplayName("Should return 200 when cancelling inventory")
    @WithMockUser
    void cancel_ReturnsOk() throws Exception {
        Inventory domain = Inventory.builder().id(1L).status(InventoryStatus.CANCELLED).build();
        InventoryResponse response = InventoryResponse.builder().id(1L).status(InventoryStatus.CANCELLED).build();

        when(useCase.cancel(1L)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/inventories/1/cancel").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));

        verify(useCase).cancel(1L);
    }
}
