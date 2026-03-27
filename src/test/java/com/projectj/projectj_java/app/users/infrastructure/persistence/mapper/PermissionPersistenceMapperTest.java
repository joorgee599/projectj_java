package com.projectj.projectj_java.app.users.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.PermissionEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class PermissionPersistenceMapperTest {

    private final PermissionPersistenceMapper mapper = Mappers.getMapper(PermissionPersistenceMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        PermissionEntity entity = PermissionEntity.builder()
                .id(1L)
                .name("CREATE_USER")
                .description("Can create users")
                .module("USERS")
                .build();

        Permission domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getName(), domain.getName());
        assertEquals(entity.getDescription(), domain.getDescription());
        assertEquals(entity.getModule(), domain.getModule());
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Permission domain = Permission.builder()
                .id(1L)
                .name("CREATE_USER")
                .description("Can create users")
                .module("USERS")
                .build();

        PermissionEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getName(), entity.getName());
        assertEquals(domain.getDescription(), entity.getDescription());
        assertEquals(domain.getModule(), entity.getModule());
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
