package com.projectj.projectj_java.app.users.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.PermissionEntity;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.RoleEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RolePersistenceMapperTest {

    private RolePersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(RolePersistenceMapper.class);
        // Wire the nested mapper
        PermissionPersistenceMapper permissionMapper = Mappers.getMapper(PermissionPersistenceMapper.class);
        ReflectionTestUtils.setField(mapper, "permissionPersistenceMapper", permissionMapper);
    }

    @Test
    void toDomain_ShouldMapCorrectly() {
        PermissionEntity pEntity = PermissionEntity.builder().id(1L).name("P1").build();
        RoleEntity entity = RoleEntity.builder()
                .id(1L)
                .name("ADMIN")
                .permissions(Set.of(pEntity))
                .build();

        Role domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getName(), domain.getName());
        assertFalse(domain.getPermissions().isEmpty());
        assertEquals("P1", domain.getPermissions().iterator().next().getName());
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        Permission pDomain = Permission.builder().id(1L).name("P1").build();
        Role domain = Role.builder()
                .id(1L)
                .name("ADMIN")
                .permissions(Set.of(pDomain))
                .build();

        RoleEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getName(), entity.getName());
        assertFalse(entity.getPermissions().isEmpty());
        assertEquals("P1", entity.getPermissions().iterator().next().getName());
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
