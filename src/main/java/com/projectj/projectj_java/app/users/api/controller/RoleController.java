package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.api.dto.request.RoleRequest;
import com.projectj.projectj_java.app.users.api.dto.response.RoleResponse;
import com.projectj.projectj_java.app.users.api.mapper.RoleApiMapper;
import com.projectj.projectj_java.app.users.application.usecase.RoleUseCase;
import com.projectj.projectj_java.shared.response.ApiReturn;
import com.projectj.projectj_java.shared.response.PagedApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "Management of user roles")
@SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final RoleUseCase useCase;
    private final RoleApiMapper mapper;

    @PostMapping
    @Operation(summary = "Create a new role")
    public ResponseEntity<ApiReturn<RoleResponse>> create(@Valid @RequestBody RoleRequest request) {
        RoleResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Role created successfully", response));
    }

    @GetMapping("/all")
    @Operation(summary = "List all roles")
    public ResponseEntity<ApiReturn<List<RoleResponse>>> getAll() {
        List<RoleResponse> response = mapper.toResponseList(useCase.getAll());
        return ResponseEntity.ok(new ApiReturn<>(true, "Roles retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all roles paginated")
    public ResponseEntity<PagedApiReturn<RoleResponse>> getAllPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        PagedApiReturn<RoleResponse> response = PagedApiReturn.ok(
                "Roles retrieved successfully",
                useCase.getAll(pageable).map(mapper::toResponse)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get role by ID")
    public ResponseEntity<ApiReturn<RoleResponse>> getById(@PathVariable Long id) {
        RoleResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Role retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a role")
    public ResponseEntity<ApiReturn<RoleResponse>> update(@PathVariable Long id,
            @Valid @RequestBody RoleRequest request) {
        RoleResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Role updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a role")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.ok(new ApiReturn<>(true, "Role deleted successfully", null));
    }

    @PostMapping("/{roleId}/permissions/{permissionId}")
    @Operation(summary = "Assign a permission to a role")
    public ResponseEntity<ApiReturn<RoleResponse>> addPermission(@PathVariable Long roleId,
            @PathVariable Long permissionId) {
        RoleResponse response = mapper.toResponse(useCase.addPermission(roleId, permissionId));
        return ResponseEntity.ok(new ApiReturn<>(true, "Permission added to role successfully", response));
    }

    @DeleteMapping("/{roleId}/permissions/{permissionId}")
    @Operation(summary = "Remove a permission from a role")
    public ResponseEntity<ApiReturn<RoleResponse>> removePermission(@PathVariable Long roleId,
            @PathVariable Long permissionId) {
        RoleResponse response = mapper.toResponse(useCase.removePermission(roleId, permissionId));
        return ResponseEntity.ok(new ApiReturn<>(true, "Permission removed from role successfully", response));
    }
}
