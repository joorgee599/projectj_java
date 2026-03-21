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
    @Mapping(target = "roleId", expression = "java(user.getRoles() != null && !user.getRoles().isEmpty() ? user.getRoles().iterator().next().getId() : null)")
    @Mapping(target = "roleName", expression = "java(user.getRoles() != null && !user.getRoles().isEmpty() ? user.getRoles().iterator().next().getName() : null)")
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
