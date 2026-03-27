package com.projectj.projectj_java.app.inventory.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;
import com.projectj.projectj_java.app.inventory.domain.model.MovementType;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryDetailEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryDetailPersistenceMapperTest {

    private final InventoryDetailPersistenceMapper mapper = Mappers.getMapper(InventoryDetailPersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        InventoryDetailEntity entity = InventoryDetailEntity.builder()
                .id(1L).inventoryId(1L).productId(10L).providerId(5L)
                .type(MovementType.ENTRADA).quantity(5)
                .unitCost(new BigDecimal("99.99"))
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();

        InventoryDetail domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getInventoryId(), domain.getInventoryId());
        assertEquals(entity.getProductId(), domain.getProductId());
        assertEquals(entity.getProviderId(), domain.getProviderId());
        assertEquals(entity.getType(), domain.getType());
        assertEquals(entity.getQuantity(), domain.getQuantity());
        assertEquals(entity.getUnitCost(), domain.getUnitCost());
    }

    @Test
    void toEntity_ShouldMapCorrectlyAndIgnoreInventoryRelation() {
        InventoryDetail domain = InventoryDetail.builder()
                .id(1L).inventoryId(1L).productId(10L).providerId(5L)
                .type(MovementType.SALIDA).quantity(3)
                .unitCost(new BigDecimal("50.00")).build();

        InventoryDetailEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getInventoryId(), entity.getInventoryId());
        assertEquals(domain.getProductId(), entity.getProductId());
        assertEquals(domain.getType(), entity.getType());
        assertEquals(domain.getQuantity(), entity.getQuantity());
        assertNull(entity.getInventory()); // @ManyToOne ignored in mapper
    }

    @Test
    void toDomainList_ShouldMapListCorrectly() {
        InventoryDetailEntity e1 = InventoryDetailEntity.builder()
                .id(1L).inventoryId(1L).productId(10L).type(MovementType.ENTRADA).quantity(5).build();
        InventoryDetailEntity e2 = InventoryDetailEntity.builder()
                .id(2L).inventoryId(1L).productId(20L).type(MovementType.SALIDA).quantity(2).build();

        List<InventoryDetail> domains = mapper.toDomainList(List.of(e1, e2));

        assertNotNull(domains);
        assertEquals(2, domains.size());
        assertEquals(1L, domains.get(0).getId());
        assertEquals(2L, domains.get(1).getId());
    }

    @Test
    void toDomain_ShouldHandleNull() {
        assertNull(mapper.toDomain(null));
    }

    @Test
    void toEntity_ShouldHandleNull() {
        assertNull(mapper.toEntity(null));
    }
}
