package com.projectj.projectj_java.app.brands.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.entity.BrandJpaEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class BrandPersistenceMapperTest {

    private final BrandPersistenceMapper mapper = Mappers.getMapper(BrandPersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        BrandJpaEntity entity = BrandJpaEntity.builder()
                .id(1L)
                .name("Sony")
                .status(1)
                .build();

        Brand domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getName(), domain.getName());
        assertEquals(entity.getStatus(), domain.getStatus());
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Brand domain = Brand.builder()
                .id(1L)
                .name("Sony")
                .status(1)
                .build();

        BrandJpaEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getName(), entity.getName());
        assertEquals(domain.getStatus(), entity.getStatus());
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
