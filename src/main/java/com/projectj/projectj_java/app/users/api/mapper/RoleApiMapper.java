package com.projectj.projectj_java.app.users.api.mapper;

import com.projectj.projectj_java.app.users.api.dto.request.RoleRequest;
import com.projectj.projectj_java.app.users.api.dto.response.RoleResponse;
import com.projectj.projectj_java.app.users.domain.model.Role;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = { PermissionApiMapper.class })
public interface RoleApiMapper {
    Role toDomain(RoleRequest request);
    RoleResponse toResponse(Role domain);
    List<RoleResponse> toResponseList(List<Role> domains);
}
