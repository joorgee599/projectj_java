package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.application.usecase.UserUseCase;
import com.projectj.projectj_java.app.users.api.dto.request.UserRequest;
import com.projectj.projectj_java.app.users.api.dto.request.UpdateUserRequest;
import com.projectj.projectj_java.app.users.api.dto.response.UserResponse;
import com.projectj.projectj_java.app.users.api.mapper.UserMapper;
import com.projectj.projectj_java.shared.response.ApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @Operation(summary = "Create a new user", description = "Creates a new user with assigned role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid request or email already exists."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @PostMapping
    public ResponseEntity<ApiReturn<UserResponse>> create(@Valid @RequestBody UserRequest request) {
        User user = userMapper.toDomain(request);
        User createdUser = userUseCase.create(user, request.roleIds(), request.permissionIds());
        UserResponse response = userMapper.toResponse(createdUser);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiReturn.ok("User created successfully", response));
    }

    @Operation(summary = "Get user by ID", description = "Retrieves a user by their ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User retrieved successfully."),
            @ApiResponse(responseCode = "404", description = "User not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiReturn<UserResponse>> getById(@PathVariable Long id) {
        User user = userUseCase.getById(id);
        UserResponse response = userMapper.toResponse(user);

        return ResponseEntity.ok(ApiReturn.ok("User retrieved successfully", response));
    }

    @Operation(summary = "Update a user", description = "Updates an existing user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated successfully."),
            @ApiResponse(responseCode = "404", description = "User not found."),
            @ApiResponse(responseCode = "400", description = "Invalid request or email already exists."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiReturn<UserResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        User user = userMapper.toDomain(request);
        User updatedUser = userUseCase.update(id, user, request.getRoleIds(), request.getPermissionIds());
        UserResponse response = userMapper.toResponse(updatedUser);

        return ResponseEntity.ok(ApiReturn.ok("User updated successfully", response));
    }

    @Operation(summary = "Delete a user", description = "Deletes a user by their ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User deleted successfully."),
            @ApiResponse(responseCode = "404", description = "User not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        userUseCase.delete(id);

        return ResponseEntity.ok(ApiReturn.ok("User deleted successfully", null));
    }

    @Operation(summary = "Update user status", description = "Updates the status of a user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User status updated successfully."),
            @ApiResponse(responseCode = "404", description = "User not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiReturn<UserResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        User user = userUseCase.updateStatus(id, status);
        UserResponse response = userMapper.toResponse(user);

        return ResponseEntity.ok(ApiReturn.ok("User status updated successfully", response));
    }

    @Operation(summary = "Assign role to user", description = "Assigns a role to a user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role assigned successfully."),
            @ApiResponse(responseCode = "404", description = "User or role not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @PostMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<ApiReturn<UserResponse>> assignRole(
            @PathVariable Long userId,
            @PathVariable Long roleId) {
        User user = userUseCase.assignRole(userId, roleId);
        UserResponse response = userMapper.toResponse(user);

        return ResponseEntity.ok(ApiReturn.ok("Role assigned successfully", response));
    }

    @Operation(summary = "Remove role from user", description = "Removes a role from a user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role removed successfully."),
            @ApiResponse(responseCode = "404", description = "User or role not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @DeleteMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<ApiReturn<UserResponse>> removeRole(
            @PathVariable Long userId,
            @PathVariable Long roleId) {
        User user = userUseCase.removeRole(userId, roleId);
        UserResponse response = userMapper.toResponse(user);

        return ResponseEntity.ok(ApiReturn.ok("Role removed successfully", response));
    }
}
