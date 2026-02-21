package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.application.usecase.UserUseCase;
import com.projectj.projectj_java.app.users.api.dto.response.UserResponse;
import com.projectj.projectj_java.app.users.api.mapper.UserMapper;
import com.projectj.projectj_java.shared.response.ApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User API", description = "Manages users in the system.")
public class UserController {

    private final UserUseCase userUseCase;
    private final UserMapper userMapper;

    @Operation(summary = "List users", description = "Retrieves a list of all users.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @GetMapping
    public ResponseEntity<ApiReturn<List<UserResponse>>> getUsers() {
        List<User> users = userUseCase.getUsers();
        List<UserResponse> response = userMapper.toResponseList(users);

        return ResponseEntity.ok(ApiReturn.ok(
                "Users retrieved successfully",
                response));
    }
}
