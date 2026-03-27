package com.projectj.projectj_java.app.users.api.mapper;

import com.projectj.projectj_java.app.users.api.dto.request.PermissionRequest;
import com.projectj.projectj_java.app.users.api.dto.response.PermissionResponse;
import com.projectj.projectj_java.app.users.domain.model.Permission;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class PermissionApiMapperTest {

    private final PermissionApiMapper mapper = Mappers.getMapper(PermissionApiMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        PermissionRequest request = PermissionRequest.builder()
                .name("NAME")
                .description("DESC")
                .module("PRODUCTS")
                .build();

        Permission result = mapper.toDomain(request);

        assertNotNull(result);
        assertEquals("NAME", result.getName());
        assertEquals("DESC", result.getDescription());
        assertEquals("PRODUCTS", result.getModule());
    }

    @Test
    void toResponse_ShouldMapCorrectly() {
        Permission domain = Permission.builder()
                .id(1L)
                .name("NAME")
                .description("DESC")
                .module("PRODUCTS")
                .build();

        PermissionResponse result = mapper.toResponse(domain);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("NAME", result.name());
        assertEquals("DESC", result.description());
        assertEquals("PRODUCTS", result.module());
    }
}
