package com.projectj.projectj_java.app.brands.api.controller;

import com.projectj.projectj_java.app.brands.api.dto.request.BrandRequest;
import com.projectj.projectj_java.app.brands.api.dto.request.UpdateBrandRequest;
import com.projectj.projectj_java.app.brands.api.dto.response.BrandResponse;
import com.projectj.projectj_java.app.brands.api.mapper.BrandApiMapper;
import com.projectj.projectj_java.app.brands.application.usecase.BrandUseCase;
import com.projectj.projectj_java.shared.response.ApiReturn;
import com.projectj.projectj_java.shared.response.PagedApiReturn;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/v1/brands")
@RequiredArgsConstructor
@Tag(name = "Brands", description = "Management of brands")
public class BrandController {

    private final BrandUseCase useCase;
    private final BrandApiMapper mapper;

    @PostMapping
    @Operation(summary = "Create a new brand")
    public ResponseEntity<ApiReturn<BrandResponse>> create(@Valid @RequestBody BrandRequest request) {
        BrandResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Brand created successfully", response));
    }

    @GetMapping("/all")
    @Operation(summary = "List all active brands without pagination")
    public ResponseEntity<ApiReturn<List<BrandResponse>>> getAllActive() {
        List<BrandResponse> response = mapper.toResponseList(useCase.getAllActive());
        return ResponseEntity.ok(new ApiReturn<>(true, "Brands retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all brands")
    public ResponseEntity<PagedApiReturn<BrandResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        PagedApiReturn<BrandResponse> response = PagedApiReturn.ok(
                "Brands retrieved successfully",
                useCase.getAll(pageable).map(mapper::toResponse)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get brand by ID")
    public ResponseEntity<ApiReturn<BrandResponse>> getById(@PathVariable Long id) {
        BrandResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Brand retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a brand")
    public ResponseEntity<ApiReturn<BrandResponse>> update(@PathVariable Long id, @Valid @RequestBody UpdateBrandRequest request) {
        BrandResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Brand updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a brand")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.ok(new ApiReturn<>(true, "Brand deleted successfully", null));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update brand status")
    public ResponseEntity<ApiReturn<BrandResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        BrandResponse response = mapper.toResponse(useCase.updateStatus(id, status));
        return ResponseEntity.ok(new ApiReturn<>(true, "Brand status updated successfully", response));
    }
}
