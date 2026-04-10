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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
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
    @DisplayName("Should return 200 and paginated list of users")
    @WithMockUser
    void getAll_ReturnsOk() throws Exception {
        User user1 = User.builder().id(1L).name("User 1").build();
        UserResponse response1 = UserResponse.builder().id(1L).name("User 1").build();
        PageRequest pageable = PageRequest.of(0, 20, Sort.by("id"));

        when(userUseCase.getAll(any())).thenReturn(new PageImpl<>(List.of(user1), pageable, 1));
        when(userMapper.toResponse(user1)).thenReturn(response1);

        mockMvc.perform(get("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(userUseCase, times(1)).getAll(any());
    }

    @Test
    @DisplayName("Should return 200 and active users list")
    @WithMockUser
    void getAllActive_ReturnsOk() throws Exception {
        User user1 = User.builder().id(1L).name("User 1").build();
        UserResponse response1 = UserResponse.builder().id(1L).name("User 1").build();

        when(userUseCase.getAllActive()).thenReturn(List.of(user1));
        when(userMapper.toResponseList(any())).thenReturn(List.of(response1));

        mockMvc.perform(get("/api/v1/users/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1));

        verify(userUseCase, times(1)).getAllActive();
    }
}
