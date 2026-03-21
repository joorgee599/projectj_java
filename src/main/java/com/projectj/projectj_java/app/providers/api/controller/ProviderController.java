package com.projectj.projectj_java.app.providers.api.controller;

import com.projectj.projectj_java.app.providers.api.dto.request.ProviderRequest;
import com.projectj.projectj_java.app.providers.api.dto.request.UpdateProviderRequest;
import com.projectj.projectj_java.app.providers.api.dto.response.ProviderResponse;
import com.projectj.projectj_java.app.providers.api.mapper.ProviderApiMapper;
import com.projectj.projectj_java.app.providers.application.usecase.ProviderUseCase;
import com.projectj.projectj_java.shared.response.ApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/providers")
@RequiredArgsConstructor
@Tag(name = "Providers", description = "Management of providers")
public class ProviderController {

    private final ProviderUseCase useCase;
    private final ProviderApiMapper mapper;

    @PostMapping
    @Operation(summary = "Create a new provider")
    public ResponseEntity<ApiReturn<ProviderResponse>> create(@Valid @RequestBody ProviderRequest request) {
        ProviderResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Provider created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all providers")
    public ResponseEntity<ApiReturn<List<ProviderResponse>>> getAll() {
        List<ProviderResponse> response = mapper.toResponseList(useCase.getAll());
        return ResponseEntity.ok(new ApiReturn<>(true, "Providers retrieved successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get provider by ID")
    public ResponseEntity<ApiReturn<ProviderResponse>> getById(@PathVariable Long id) {
        ProviderResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Provider retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a provider")
    public ResponseEntity<ApiReturn<ProviderResponse>> update(@PathVariable Long id, @Valid @RequestBody UpdateProviderRequest request) {
        ProviderResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Provider updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a provider")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.ok(new ApiReturn<>(true, "Provider deleted successfully", null));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update provider status")
    public ResponseEntity<ApiReturn<ProviderResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        ProviderResponse response = mapper.toResponse(useCase.updateStatus(id, status));
        return ResponseEntity.ok(new ApiReturn<>(true, "Provider status updated successfully", response));
    }
}
