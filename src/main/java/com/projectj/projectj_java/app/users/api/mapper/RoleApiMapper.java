package com.projectj.projectj_java.app.users.api.mapper;

import com.projectj.projectj_java.app.users.api.dto.request.RoleRequest;
import com.projectj.projectj_java.app.users.api.dto.response.RoleResponse;
import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.model.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = { PermissionApiMapper.class })
public interface RoleApiMapper {

    @Mapping(target = "permissions", source = "permissionIds", qualifiedByName = "idsToPermissions")
    Role toDomain(RoleRequest request);

    RoleResponse toResponse(Role domain);

    List<RoleResponse> toResponseList(List<Role> domains);

    @Named("idsToPermissions")
    default Set<Permission> idsToPermissions(Set<Long> ids) {
        if (ids == null) return null;
        return ids.stream()
                .map(id -> Permission.builder().id(id).build())
                .collect(Collectors.toSet());
    }
}
