package com.projectj.projectj_java.app.products.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.app.products.infrastructure.persistence.entity.ProductJpaEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductPersistenceMapperTest {

    private final ProductPersistenceMapper mapper = Mappers.getMapper(ProductPersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        ProductJpaEntity entity = ProductJpaEntity.builder()
                .id(1L)
                .name("Product Test")
                .price(BigDecimal.TEN)
                .code("P001")
                .minStock(5)
                .maxStock(100)
                .build();

        Product domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getName(), domain.getName());
        assertEquals(entity.getPrice(), domain.getPrice());
        assertEquals(entity.getCode(), domain.getCode());
        assertEquals(entity.getMinStock(), domain.getMinStock());
        assertEquals(entity.getMaxStock(), domain.getMaxStock());
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Product domain = Product.builder()
                .id(1L)
                .name("Product Test")
                .price(BigDecimal.TEN)
                .code("P001")
                .minStock(5)
                .maxStock(100)
                .build();

        ProductJpaEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getName(), entity.getName());
        assertEquals(domain.getPrice(), entity.getPrice());
        assertEquals(domain.getCode(), entity.getCode());
        assertEquals(domain.getMinStock(), entity.getMinStock());
        assertEquals(domain.getMaxStock(), entity.getMaxStock());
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
