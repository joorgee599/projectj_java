package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.api.dto.response.UserResponse;
import com.projectj.projectj_java.app.users.api.mapper.UserMapper;
import com.projectj.projectj_java.app.users.application.usecase.UserUseCase;
import com.projectj.projectj_java.app.users.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserUseCase userUseCase;

    @MockBean
    private UserMapper userMapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Test
    @DisplayName("Should return 200 and list of users")
    @org.springframework.security.test.context.support.WithMockUser
    void getUsers_ReturnsOk() throws Exception {
        // Arrange
        User user1 = User.builder().id(1L).name("User 1").build();
        UserResponse response1 = UserResponse.builder().id(1L).name("User 1").build();

        List<User> users = Arrays.asList(user1);
        List<UserResponse> responses = Arrays.asList(response1);

        when(userUseCase.getUsers()).thenReturn(users);
        when(userMapper.toResponseList(users)).thenReturn(responses);

        // Act & Assert
        mockMvc.perform(get("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("User 1"));

        verify(userUseCase, times(1)).getUsers();
        verify(userMapper, times(1)).toResponseList(users);
    }
}
