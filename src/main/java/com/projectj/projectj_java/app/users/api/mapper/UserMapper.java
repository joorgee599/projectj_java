package com.projectj.projectj_java.app.users.api.mapper;

import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.api.dto.request.UserRequest;
import com.projectj.projectj_java.app.users.api.dto.response.UserResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);

    User toDomain(UserRequest request);

    List<UserResponse> toResponseList(List<User> users);
}
