package com.projectj.projectj_java.app.users.api.mapper;

import com.projectj.projectj_java.app.users.api.dto.request.UserRequest;
import com.projectj.projectj_java.app.users.api.dto.response.UserResponse;
import com.projectj.projectj_java.app.users.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Test
    @DisplayName("Should map User domain model to UserResponse record")
    void toResponse_Successful() {
        // Arrange
        User user = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .build();

        // Act
        UserResponse response = userMapper.toResponse(user);

        // Assert
        assertNotNull(response);
        assertEquals(user.getId(), response.id());
        assertEquals(user.getName(), response.name());
        assertEquals(user.getEmail(), response.email());
    }

    @Test
    @DisplayName("Should map UserRequest record to User domain model")
    void toDomain_Successful() {
        // Arrange
        UserRequest request = UserRequest.builder()
                .name("Jane Doe")
                .email("jane@example.com")
                .build();

        // Act
        User user = userMapper.toDomain(request);

        // Assert
        assertNotNull(user);
        assertEquals(request.name(), user.getName());
        assertEquals(request.email(), user.getEmail());
    }

    @Test
    @DisplayName("Should map list of User models to list of UserResponse records")
    void toResponseList_Successful() {
        // Arrange
        User user1 = User.builder().id(1L).name("User 1").build();
        User user2 = User.builder().id(2L).name("User 2").build();
        List<User> users = Arrays.asList(user1, user2);

        // Act
        List<UserResponse> responses = userMapper.toResponseList(users);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(user1.getId(), responses.get(0).id());
        assertEquals(user2.getId(), responses.get(1).id());
    }
}
