package com.projectj.projectj_java.app.users.api.mapper;

import com.projectj.projectj_java.app.users.api.dto.request.PermissionRequest;
import com.projectj.projectj_java.app.users.api.dto.response.PermissionResponse;
import com.projectj.projectj_java.app.users.domain.model.Permission;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionApiMapper {
    Permission toDomain(PermissionRequest request);
    PermissionResponse toResponse(Permission domain);
    List<PermissionResponse> toResponseList(List<Permission> domains);
}
