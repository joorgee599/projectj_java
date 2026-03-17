package com.projectj.projectj_java.app.users.api.mapper;

import com.projectj.projectj_java.app.users.api.dto.request.RoleRequest;
import com.projectj.projectj_java.app.users.api.dto.response.RoleResponse;
import com.projectj.projectj_java.app.users.domain.model.Role;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class RoleApiMapperTest {

    private final RoleApiMapper mapper = Mappers.getMapper(RoleApiMapper.class);
    private final PermissionApiMapper permissionMapper = Mappers.getMapper(PermissionApiMapper.class);

    @Test
    void toDomain_ShouldMapCorrectly() {
        // Inject permission mapper dependency
        ReflectionTestUtils.setField(mapper, "permissionApiMapper", permissionMapper);

        RoleRequest request = RoleRequest.builder()
                .name("ADMIN")
                .description("Admin role")
                .build();

        Role result = mapper.toDomain(request);

        assertNotNull(result);
        assertEquals("ADMIN", result.getName());
    }

    @Test
    void toResponse_ShouldMapCorrectly() {
        ReflectionTestUtils.setField(mapper, "permissionApiMapper", permissionMapper);

        Role domain = Role.builder()
                .id(1L)
                .name("ADMIN")
                .description("Admin role")
                .permissions(new HashSet<>())
                .build();

        RoleResponse result = mapper.toResponse(domain);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("ADMIN", result.name());
    }
}
