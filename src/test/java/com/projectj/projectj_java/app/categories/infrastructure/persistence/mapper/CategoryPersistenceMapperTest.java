package com.projectj.projectj_java.app.categories.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.categories.domain.model.Category;
import com.projectj.projectj_java.app.categories.infrastructure.persistence.entity.CategoryJpaEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class CategoryPersistenceMapperTest {

    private final CategoryPersistenceMapper mapper = Mappers.getMapper(CategoryPersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        CategoryJpaEntity entity = CategoryJpaEntity.builder()
                .id(1L)
                .name("Electronics")
                .status(1)
                .build();

        Category domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getName(), domain.getName());
        assertEquals(entity.getStatus(), domain.getStatus());
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Category domain = Category.builder()
                .id(1L)
                .name("Electronics")
                .status(1)
                .build();

        CategoryJpaEntity entity = mapper.toEntity(domain);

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
