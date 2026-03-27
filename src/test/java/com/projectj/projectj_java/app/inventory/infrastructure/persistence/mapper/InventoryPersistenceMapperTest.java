package com.projectj.projectj_java.app.inventory.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryStatus;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryPersistenceMapperTest {

    private final InventoryPersistenceMapper mapper = Mappers.getMapper(InventoryPersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        InventoryEntity entity = InventoryEntity.builder()
                .id(1L).userId(1L).document("INV-001")
                .description("Test inventory")
                .status(InventoryStatus.DRAFT)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();

        Inventory domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getUserId(), domain.getUserId());
        assertEquals(entity.getDocument(), domain.getDocument());
        assertEquals(entity.getDescription(), domain.getDescription());
        assertEquals(entity.getStatus(), domain.getStatus());
        assertNull(domain.getDetails()); // details are ignored in mapper
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Inventory domain = Inventory.builder()
                .id(1L).userId(1L).document("INV-001")
                .description("Test inventory")
                .status(InventoryStatus.CONFIRMED)
                .referenceType("SALE").referenceId(5L)
                .build();

        InventoryEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getUserId(), entity.getUserId());
        assertEquals(domain.getDocument(), entity.getDocument());
        assertEquals(domain.getStatus(), entity.getStatus());
        assertEquals(domain.getReferenceType(), entity.getReferenceType());
        assertEquals(domain.getReferenceId(), entity.getReferenceId());
        assertNull(entity.getDetails()); // details are ignored in mapper
    }

    @Test
    void toDomainList_ShouldMapListCorrectly() {
        InventoryEntity e1 = InventoryEntity.builder().id(1L).userId(1L).status(InventoryStatus.DRAFT).build();
        InventoryEntity e2 = InventoryEntity.builder().id(2L).userId(2L).status(InventoryStatus.CONFIRMED).build();

        List<Inventory> domains = mapper.toDomainList(List.of(e1, e2));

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
