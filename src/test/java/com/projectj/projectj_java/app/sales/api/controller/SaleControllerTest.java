package com.projectj.projectj_java.app.sales.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projectj.projectj_java.app.sales.api.dto.request.CreateSaleRequest;
import com.projectj.projectj_java.app.sales.api.dto.request.SaleDetailRequest;
import com.projectj.projectj_java.app.sales.api.dto.request.UpdateSaleRequest;
import com.projectj.projectj_java.app.sales.api.dto.response.SaleDetailResponse;
import com.projectj.projectj_java.app.sales.api.dto.response.SaleResponse;
import com.projectj.projectj_java.app.sales.api.mapper.SaleApiMapper;
import com.projectj.projectj_java.app.sales.application.usecase.SaleUseCase;
import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@WebMvcTest(SaleController.class)
class SaleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SaleUseCase useCase;

    @MockBean
    private SaleApiMapper mapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Autowired
    private ObjectMapper objectMapper;

    private SaleResponse buildResponse() {
        return SaleResponse.builder()
                .id(1L).clientId(5L).userId(1L)
                .totalAmount(new BigDecimal("2000.00"))
                .paymentMethod("CASH")
                .status(SaleStatus.PENDING)
                .details(List.of(SaleDetailResponse.builder()
                        .id(1L).saleId(1L).productId(10L)
                        .quantity(2).unitPrice(new BigDecimal("1000.00"))
                        .subtotal(new BigDecimal("2000.00")).build()))
                .build();
    }

    // ---- Admin CRUD ----

    @Test
    @DisplayName("Should return 201 when creating a sale")
    @WithMockUser
    void create_ReturnsCreated() throws Exception {
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();

        when(mapper.toDomain(any(CreateSaleRequest.class))).thenReturn(domain);
        when(useCase.create(any(Sale.class))).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        String body = """
                {
                  "userId": 1,
                  "clientId": 5,
                  "paymentMethod": "CASH"
                }""";

        mockMvc.perform(post("/api/v1/sales")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase).create(any(Sale.class));
    }

    @Test
    @DisplayName("Should return 200 and paginated list of sales")
    @WithMockUser
    void getAll_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();
        Page<Sale> salePage = new PageImpl<>(List.of(domain), PageRequest.of(0, 20), 1);

        when(useCase.getAll(any(Pageable.class))).thenReturn(salePage);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(get("/api/v1/sales").contentType(MediaType.APPLICATION_JSON))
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
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();

        when(useCase.getAll()).thenReturn(Collections.singletonList(domain));
        when(mapper.toResponseList(anyList())).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/v1/sales/all").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(useCase).getAll();
    }

    @Test
    @DisplayName("Should return 200 and sale by ID")
    @WithMockUser
    void getById_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();

        when(useCase.getById(1L)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(get("/api/v1/sales/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase).getById(1L);
    }

    @Test
    @DisplayName("Should return 200 and sales by client ID")
    @WithMockUser
    void getByClientId_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();

        when(useCase.getByClientId(5L)).thenReturn(Collections.singletonList(domain));
        when(mapper.toResponseList(anyList())).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/v1/sales/client/5").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(useCase).getByClientId(5L);
    }

    @Test
    @DisplayName("Should return 200 when updating a sale")
    @WithMockUser
    void update_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();

        when(mapper.toDomain(any(UpdateSaleRequest.class))).thenReturn(domain);
        when(useCase.update(eq(1L), any(Sale.class))).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        String body = "{\"paymentMethod\": \"CARD\"}";

        mockMvc.perform(put("/api/v1/sales/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase).update(eq(1L), any(Sale.class));
    }

    @Test
    @DisplayName("Should return 200 when deleting a sale")
    @WithMockUser
    void delete_ReturnsOk() throws Exception {
        doNothing().when(useCase).delete(1L);

        mockMvc.perform(delete("/api/v1/sales/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase).delete(1L);
    }

    @Test
    @DisplayName("Should return 200 with CONFIRMED status when confirming a sale")
    @WithMockUser
    void confirm_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).status(SaleStatus.CONFIRMED).build();
        SaleResponse response = SaleResponse.builder().id(1L).status(SaleStatus.CONFIRMED).build();

        when(useCase.confirm(1L)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/sales/1/confirm").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));

        verify(useCase).confirm(1L);
    }

    @Test
    @DisplayName("Should return 200 with CANCELLED status when cancelling a sale")
    @WithMockUser
    void cancel_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).status(SaleStatus.CANCELLED).build();
        SaleResponse response = SaleResponse.builder().id(1L).status(SaleStatus.CANCELLED).build();

        when(useCase.cancel(1L)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/sales/1/cancel").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));

        verify(useCase).cancel(1L);
    }

    // ---- Cart operations ----

    @Test
    @DisplayName("Should return 200 and cart for client")
    @WithMockUser
    void getOrCreateCart_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).status(SaleStatus.PENDING).build();
        SaleResponse response = buildResponse();

        when(useCase.getOrCreateCart(5L, 1L)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(get("/api/v1/sales/cart")
                        .param("clientId", "5")
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase).getOrCreateCart(5L, 1L);
    }

    @Test
    @DisplayName("Should return 200 when adding item to cart")
    @WithMockUser
    void addItem_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();

        when(mapper.toDomain(any(SaleDetailRequest.class))).thenReturn(
                com.projectj.projectj_java.app.sales.domain.model.SaleDetail.builder().productId(10L).quantity(2).build());
        when(useCase.addItem(eq(1L), any())).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        String body = "{\"productId\": 10, \"quantity\": 2}";

        mockMvc.perform(post("/api/v1/sales/1/items")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(useCase).addItem(eq(1L), any());
    }

    @Test
    @DisplayName("Should return 200 when updating item quantity")
    @WithMockUser
    void updateItem_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();

        when(useCase.updateItem(1L, 1L, 5)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/sales/1/items/1")
                        .with(csrf())
                        .param("quantity", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase).updateItem(1L, 1L, 5);
    }

    @Test
    @DisplayName("Should return 200 when removing item from cart")
    @WithMockUser
    void removeItem_ReturnsOk() throws Exception {
        Sale domain = Sale.builder().id(1L).build();
        SaleResponse response = buildResponse();

        when(useCase.removeItem(1L, 1L)).thenReturn(domain);
        when(mapper.toResponse(domain)).thenReturn(response);

        mockMvc.perform(delete("/api/v1/sales/1/items/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(useCase).removeItem(1L, 1L);
    }
}
