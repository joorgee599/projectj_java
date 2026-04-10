package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.api.dto.request.PermissionRequest;
import com.projectj.projectj_java.app.users.api.dto.response.PermissionResponse;
import com.projectj.projectj_java.app.users.api.mapper.PermissionApiMapper;
import com.projectj.projectj_java.app.users.application.usecase.PermissionUseCase;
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
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
@Tag(name = "Permissions", description = "Management of user permissions")
@SecurityRequirement(name = "bearerAuth")
public class PermissionController {

    private final PermissionUseCase useCase;
    private final PermissionApiMapper mapper;

    @PostMapping
    @Operation(summary = "Create a new permission")
    public ResponseEntity<ApiReturn<PermissionResponse>> create(@Valid @RequestBody PermissionRequest request) {
        PermissionResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Permission created successfully", response));
    }

    @GetMapping("/all")
    @Operation(summary = "List all permissions without pagination")
    public ResponseEntity<ApiReturn<List<PermissionResponse>>> getAllUnpaged() {
        List<PermissionResponse> response = mapper.toResponseList(useCase.getAllUnpaged());
        return ResponseEntity.ok(new ApiReturn<>(true, "Permissions retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all permissions")
    public ResponseEntity<PagedApiReturn<PermissionResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        PagedApiReturn<PermissionResponse> response = PagedApiReturn.ok(
                "Permissions retrieved successfully",
                useCase.getAll(pageable).map(mapper::toResponse)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get permission by ID")
    public ResponseEntity<ApiReturn<PermissionResponse>> getById(@PathVariable Long id) {
        PermissionResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Permission retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a permission")
    public ResponseEntity<ApiReturn<PermissionResponse>> update(@PathVariable Long id, @Valid @RequestBody PermissionRequest request) {
        PermissionResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Permission updated successfully", response));
    }
}
