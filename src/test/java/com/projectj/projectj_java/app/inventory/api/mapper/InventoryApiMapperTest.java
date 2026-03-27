package com.projectj.projectj_java.app.inventory.api.mapper;

import com.projectj.projectj_java.app.inventory.api.dto.request.CreateInventoryRequest;
import com.projectj.projectj_java.app.inventory.api.dto.request.InventoryDetailRequest;
import com.projectj.projectj_java.app.inventory.api.dto.request.UpdateInventoryRequest;
import com.projectj.projectj_java.app.inventory.api.dto.response.InventoryDetailResponse;
import com.projectj.projectj_java.app.inventory.api.dto.response.InventoryResponse;
import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryStatus;
import com.projectj.projectj_java.app.inventory.domain.model.MovementType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryApiMapperTest {

    private final InventoryApiMapper mapper = Mappers.getMapper(InventoryApiMapper.class);

    @Test
    @DisplayName("Should map CreateInventoryRequest to Inventory domain (ignoring id, status, timestamps)")
    void toDomain_CreateRequest_Successful() {
        InventoryDetailRequest detailReq = InventoryDetailRequest.builder()
                .productId(10L).type(MovementType.ENTRADA).quantity(5).unitCost(new BigDecimal("10.00")).build();
        CreateInventoryRequest request = CreateInventoryRequest.builder()
                .userId(1L).document("INV-001").description("Test inventory")
                .details(List.of(detailReq)).build();

        Inventory domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertNull(domain.getId());
        assertNull(domain.getStatus());
        assertEquals(1L, domain.getUserId());
        assertEquals("INV-001", domain.getDocument());
        assertEquals("Test inventory", domain.getDescription());
        assertNotNull(domain.getDetails());
        assertEquals(1, domain.getDetails().size());
    }

    @Test
    @DisplayName("Should map UpdateInventoryRequest to Inventory domain (ignoring id, status, timestamps)")
    void toDomain_UpdateRequest_Successful() {
        UpdateInventoryRequest request = UpdateInventoryRequest.builder()
                .description("Updated description").document("INV-002").build();

        Inventory domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertNull(domain.getId());
        assertNull(domain.getStatus());
        assertEquals("Updated description", domain.getDescription());
        assertEquals("INV-002", domain.getDocument());
    }

    @Test
    @DisplayName("Should map Inventory domain to InventoryResponse")
    void toResponse_Successful() {
        InventoryDetail detail = InventoryDetail.builder()
                .id(1L).inventoryId(1L).productId(10L)
                .type(MovementType.ENTRADA).quantity(5).build();
        Inventory domain = Inventory.builder()
                .id(1L).userId(1L).document("INV-001")
                .status(InventoryStatus.DRAFT)
                .details(List.of(detail)).build();

        InventoryResponse response = mapper.toResponse(domain);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("INV-001", response.document());
        assertEquals(InventoryStatus.DRAFT, response.status());
        assertNotNull(response.details());
        assertEquals(1, response.details().size());
    }

    @Test
    @DisplayName("Should map list of Inventory domains to list of InventoryResponse")
    void toResponseList_Successful() {
        Inventory i1 = Inventory.builder().id(1L).userId(1L).status(InventoryStatus.DRAFT).build();
        Inventory i2 = Inventory.builder().id(2L).userId(2L).status(InventoryStatus.CONFIRMED).build();

        List<InventoryResponse> responses = mapper.toResponseList(List.of(i1, i2));

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals(2L, responses.get(1).id());
    }

    @Test
    @DisplayName("Should map InventoryDetailRequest to InventoryDetail domain (ignoring id, inventoryId, timestamps)")
    void detailToDomain_Successful() {
        InventoryDetailRequest request = InventoryDetailRequest.builder()
                .productId(10L).providerId(5L)
                .type(MovementType.SALIDA).quantity(3)
                .unitCost(new BigDecimal("50.00")).build();

        InventoryDetail domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertNull(domain.getId());
        assertNull(domain.getInventoryId());
        assertEquals(10L, domain.getProductId());
        assertEquals(5L, domain.getProviderId());
        assertEquals(MovementType.SALIDA, domain.getType());
        assertEquals(3, domain.getQuantity());
    }

    @Test
    @DisplayName("Should map InventoryDetail domain to InventoryDetailResponse")
    void detailToResponse_Successful() {
        InventoryDetail detail = InventoryDetail.builder()
                .id(1L).inventoryId(1L).productId(10L).providerId(5L)
                .type(MovementType.ENTRADA).quantity(5)
                .unitCost(new BigDecimal("100.00")).build();

        InventoryDetailResponse response = mapper.toResponse(detail);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(1L, response.inventoryId());
        assertEquals(10L, response.productId());
        assertEquals(MovementType.ENTRADA, response.type());
        assertEquals(5, response.quantity());
        assertEquals(new BigDecimal("100.00"), response.unitCost());
    }

    @Test
    @DisplayName("Should handle null input gracefully")
    void toResponse_NullInput() {
        assertNull(mapper.toResponse((Inventory) null));
    }
}
