package com.projectj.projectj_java.app.sales.api.mapper;

import com.projectj.projectj_java.app.sales.api.dto.request.CreateSaleRequest;
import com.projectj.projectj_java.app.sales.api.dto.request.SaleDetailRequest;
import com.projectj.projectj_java.app.sales.api.dto.request.UpdateSaleRequest;
import com.projectj.projectj_java.app.sales.api.dto.response.SaleDetailResponse;
import com.projectj.projectj_java.app.sales.api.dto.response.SaleResponse;
import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;
import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SaleApiMapperTest {

    private final SaleApiMapper mapper = Mappers.getMapper(SaleApiMapper.class);

    @Test
    @DisplayName("Should map CreateSaleRequest to Sale domain (ignoring id, status, totalAmount, timestamps)")
    void toDomain_CreateRequest_Successful() {
        SaleDetailRequest detailReq = new SaleDetailRequest(10L, 3);
        CreateSaleRequest request = CreateSaleRequest.builder()
                .clientId(5L).userId(1L)
                .paymentMethod("CASH").description("Test sale")
                .details(List.of(detailReq))
                .build();

        Sale domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertNull(domain.getId());
        assertNull(domain.getStatus());
        assertNull(domain.getTotalAmount());
        assertEquals(5L, domain.getClientId());
        assertEquals(1L, domain.getUserId());
        assertEquals("CASH", domain.getPaymentMethod());
        assertNotNull(domain.getDetails());
        assertEquals(1, domain.getDetails().size());
        assertEquals(10L, domain.getDetails().get(0).getProductId());
        assertEquals(3, domain.getDetails().get(0).getQuantity());
    }

    @Test
    @DisplayName("Should map UpdateSaleRequest to Sale domain (ignoring id, status, totalAmount, timestamps)")
    void toDomain_UpdateRequest_Successful() {
        UpdateSaleRequest request = UpdateSaleRequest.builder()
                .paymentMethod("CARD").description("Updated description")
                .build();

        Sale domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertNull(domain.getId());
        assertNull(domain.getStatus());
        assertEquals("CARD", domain.getPaymentMethod());
        assertEquals("Updated description", domain.getDescription());
    }

    @Test
    @DisplayName("Should map Sale domain to SaleResponse")
    void toResponse_Successful() {
        SaleDetail detail = SaleDetail.builder()
                .id(1L).saleId(1L).productId(10L)
                .quantity(2).unitPrice(new BigDecimal("1000.00"))
                .subtotal(new BigDecimal("2000.00"))
                .build();
        Sale domain = Sale.builder()
                .id(1L).clientId(5L).userId(1L)
                .totalAmount(new BigDecimal("2000.00"))
                .paymentMethod("CASH")
                .status(SaleStatus.PENDING)
                .details(List.of(detail))
                .build();

        SaleResponse response = mapper.toResponse(domain);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(5L, response.clientId());
        assertEquals(new BigDecimal("2000.00"), response.totalAmount());
        assertEquals(SaleStatus.PENDING, response.status());
        assertNotNull(response.details());
        assertEquals(1, response.details().size());
    }

    @Test
    @DisplayName("Should map list of Sale domains to list of SaleResponse")
    void toResponseList_Successful() {
        Sale s1 = Sale.builder().id(1L).userId(1L).status(SaleStatus.PENDING).totalAmount(BigDecimal.ZERO).build();
        Sale s2 = Sale.builder().id(2L).userId(2L).status(SaleStatus.CONFIRMED).totalAmount(BigDecimal.ZERO).build();

        List<SaleResponse> responses = mapper.toResponseList(List.of(s1, s2));

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals(2L, responses.get(1).id());
    }

    @Test
    @DisplayName("Should map SaleDetailRequest to SaleDetail domain (ignoring id, saleId, unitPrice, subtotal, timestamps)")
    void detailToDomain_Successful() {
        SaleDetailRequest request = new SaleDetailRequest(10L, 5);

        SaleDetail domain = mapper.toDomain(request);

        assertNotNull(domain);
        assertNull(domain.getId());
        assertNull(domain.getSaleId());
        assertNull(domain.getUnitPrice());
        assertNull(domain.getSubtotal());
        assertEquals(10L, domain.getProductId());
        assertEquals(5, domain.getQuantity());
    }

    @Test
    @DisplayName("Should map SaleDetail domain to SaleDetailResponse")
    void detailToResponse_Successful() {
        SaleDetail detail = SaleDetail.builder()
                .id(1L).saleId(1L).productId(10L)
                .quantity(3).unitPrice(new BigDecimal("500.00"))
                .subtotal(new BigDecimal("1500.00"))
                .build();

        SaleDetailResponse response = mapper.toDetailResponse(detail);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(1L, response.saleId());
        assertEquals(10L, response.productId());
        assertEquals(3, response.quantity());
        assertEquals(new BigDecimal("500.00"), response.unitPrice());
        assertEquals(new BigDecimal("1500.00"), response.subtotal());
    }

    @Test
    @DisplayName("Should handle null input gracefully")
    void toResponse_NullInput() {
        assertNull(mapper.toResponse((Sale) null));
    }
}
