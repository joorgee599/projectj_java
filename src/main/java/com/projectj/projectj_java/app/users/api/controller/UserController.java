package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.application.usecase.UserUseCase;
import com.projectj.projectj_java.app.users.api.dto.request.UserRequest;
import com.projectj.projectj_java.app.users.api.dto.request.UpdateUserRequest;
import com.projectj.projectj_java.app.users.api.dto.response.UserResponse;
import com.projectj.projectj_java.app.users.api.mapper.UserMapper;
import com.projectj.projectj_java.shared.response.ApiReturn;
import com.projectj.projectj_java.shared.response.PagedApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

    @GetMapping("/all")
    @Operation(summary = "List all active users")
    public ResponseEntity<ApiReturn<List<UserResponse>>> getAllActive() {
        List<UserResponse> response = userMapper.toResponseList(userUseCase.getAllActive());
        return ResponseEntity.ok(ApiReturn.ok("Users retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all users paginated")
    public ResponseEntity<PagedApiReturn<UserResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        PagedApiReturn<UserResponse> response = PagedApiReturn.ok(
                "Users retrieved successfully",
                userUseCase.getAll(pageable).map(userMapper::toResponse)
        );
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Create a new user", description = "Creates a new user with assigned role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid request or email already exists."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    @PostMapping
    public ResponseEntity<ApiReturn<UserResponse>> create(@Valid @RequestBody UserRequest request) {
        UserResponse response = userMapper.toResponse(userUseCase.create(userMapper.toDomain(request), request.roleIds(), request.permissionIds()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiReturn.ok("User created successfully", response));
    }

    @Operation(summary = "Get user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiReturn<UserResponse>> getById(@PathVariable Long id) {
        UserResponse response = userMapper.toResponse(userUseCase.getById(id));
        return ResponseEntity.ok(ApiReturn.ok("User retrieved successfully", response));
    }

    @Operation(summary = "Update a user")
    @PutMapping("/{id}")
    public ResponseEntity<ApiReturn<UserResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        UserResponse response = userMapper.toResponse(userUseCase.update(id, userMapper.toDomain(request), request.getRoleIds(), request.getPermissionIds()));
        return ResponseEntity.ok(ApiReturn.ok("User updated successfully", response));
    }

    @Operation(summary = "Delete a user")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        userUseCase.delete(id);

        return ResponseEntity.ok(ApiReturn.ok("User deleted successfully", null));
    }

    @Operation(summary = "Update user status")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiReturn<UserResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        UserResponse response = userMapper.toResponse(userUseCase.updateStatus(id, status));
        return ResponseEntity.ok(ApiReturn.ok("User status updated successfully", response));
    }

    @Operation(summary = "Assign role to user")
    @PostMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<ApiReturn<UserResponse>> assignRole(
            @PathVariable Long userId,
            @PathVariable Long roleId) {
        UserResponse response = userMapper.toResponse(userUseCase.assignRole(userId, roleId));
        return ResponseEntity.ok(ApiReturn.ok("Role assigned successfully", response));
    }

    @Operation(summary = "Remove role from user")
    @DeleteMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<ApiReturn<UserResponse>> removeRole(
            @PathVariable Long userId,
            @PathVariable Long roleId) {
        UserResponse response = userMapper.toResponse(userUseCase.removeRole(userId, roleId));
        return ResponseEntity.ok(ApiReturn.ok("Role removed successfully", response));
    }
}
