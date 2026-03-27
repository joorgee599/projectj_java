package com.projectj.projectj_java.app.sales.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;
import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.entity.SaleDetailEntity;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.entity.SaleEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SalePersistenceMapperTest {

    private final SalePersistenceMapper mapper = Mappers.getMapper(SalePersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        SaleEntity entity = SaleEntity.builder()
                .id(1L).clientId(5L).userId(1L)
                .totalAmount(new BigDecimal("2000.00"))
                .paymentMethod("CASH")
                .description("Test sale")
                .status(SaleStatus.PENDING)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();

        Sale domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getClientId(), domain.getClientId());
        assertEquals(entity.getUserId(), domain.getUserId());
        assertEquals(entity.getTotalAmount(), domain.getTotalAmount());
        assertEquals(entity.getPaymentMethod(), domain.getPaymentMethod());
        assertEquals(entity.getStatus(), domain.getStatus());
        assertNull(domain.getDetails()); // details are ignored in mapper
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Sale domain = Sale.builder()
                .id(1L).clientId(5L).userId(1L)
                .totalAmount(new BigDecimal("3000.00"))
                .paymentMethod("CARD")
                .status(SaleStatus.CONFIRMED)
                .build();

        SaleEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getClientId(), entity.getClientId());
        assertEquals(domain.getUserId(), entity.getUserId());
        assertEquals(domain.getTotalAmount(), entity.getTotalAmount());
        assertEquals(domain.getStatus(), entity.getStatus());
        assertNull(entity.getDetails()); // details are ignored in mapper
    }

    @Test
    void toDomainList_ShouldMapListCorrectly() {
        SaleEntity e1 = SaleEntity.builder().id(1L).userId(1L).status(SaleStatus.PENDING).totalAmount(BigDecimal.ZERO).build();
        SaleEntity e2 = SaleEntity.builder().id(2L).userId(2L).status(SaleStatus.CONFIRMED).totalAmount(BigDecimal.ZERO).build();

        List<Sale> domains = mapper.toDomainList(List.of(e1, e2));

        assertNotNull(domains);
        assertEquals(2, domains.size());
        assertEquals(1L, domains.get(0).getId());
        assertEquals(2L, domains.get(1).getId());
    }

    @Test
    void toDomain_Detail_ShouldMapCorrectly() {
        SaleDetailEntity entity = SaleDetailEntity.builder()
                .id(1L).saleId(1L).productId(10L)
                .quantity(2)
                .unitPrice(new BigDecimal("1000.00"))
                .subtotal(new BigDecimal("2000.00"))
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();

        SaleDetail domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getSaleId(), domain.getSaleId());
        assertEquals(entity.getProductId(), domain.getProductId());
        assertEquals(entity.getQuantity(), domain.getQuantity());
        assertEquals(entity.getUnitPrice(), domain.getUnitPrice());
        assertEquals(entity.getSubtotal(), domain.getSubtotal());
    }

    @Test
    void toEntity_Detail_ShouldMapCorrectly() {
        SaleDetail domain = SaleDetail.builder()
                .id(1L).saleId(1L).productId(10L)
                .quantity(5)
                .unitPrice(new BigDecimal("500.00"))
                .subtotal(new BigDecimal("2500.00"))
                .build();

        SaleDetailEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getSaleId(), entity.getSaleId());
        assertEquals(domain.getProductId(), entity.getProductId());
        assertEquals(domain.getQuantity(), entity.getQuantity());
        assertEquals(domain.getUnitPrice(), entity.getUnitPrice());
        assertEquals(domain.getSubtotal(), entity.getSubtotal());
        assertNull(entity.getSale()); // sale reference is ignored in mapper
    }

    @Test
    void toDomain_ShouldHandleNull() {
        assertNull(mapper.toDomain((SaleEntity) null));
    }

    @Test
    void toEntity_ShouldHandleNull() {
        assertNull(mapper.toEntity((Sale) null));
    }
}
