package com.projectj.projectj_java.app.users.api.mapper;

import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.api.dto.request.UserRequest;
import com.projectj.projectj_java.app.users.api.dto.request.UpdateUserRequest;
import com.projectj.projectj_java.app.users.api.dto.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "roleIds", expression = "java(user.getRoles() != null ? user.getRoles().stream().map(r -> r.getId()).collect(java.util.stream.Collectors.toList()) : java.util.Collections.emptyList())")
    @Mapping(target = "roleNames", expression = "java(user.getRoles() != null ? user.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toList()) : java.util.Collections.emptyList())")
    @Mapping(target = "permissionIds", expression = "java(user.getDirectPermissions() != null ? user.getDirectPermissions().stream().map(p -> p.getId()).collect(java.util.stream.Collectors.toList()) : java.util.Collections.emptyList())")
    @Mapping(target = "permissionNames", expression = "java(user.getDirectPermissions() != null ? user.getDirectPermissions().stream().map(p -> p.getName()).collect(java.util.stream.Collectors.toList()) : java.util.Collections.emptyList())")
    UserResponse toResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "directPermissions", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toDomain(UserRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "directPermissions", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toDomain(UpdateUserRequest request);

    List<UserResponse> toResponseList(List<User> users);
}
