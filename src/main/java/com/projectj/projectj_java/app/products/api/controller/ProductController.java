package com.projectj.projectj_java.app.products.api.controller;

import com.projectj.projectj_java.app.products.api.dto.request.ProductRequest;
import com.projectj.projectj_java.app.products.api.dto.request.UpdateProductRequest;
import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.api.mapper.ProductApiMapper;
import com.projectj.projectj_java.app.products.application.usecase.ProductUseCase;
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
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Management of products")
public class ProductController {

    private final ProductUseCase useCase;
    private final ProductApiMapper mapper;

    @PostMapping
    @Operation(summary = "Create a new product")
    public ResponseEntity<ApiReturn<ProductResponse>> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Product created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all products")
    public ResponseEntity<ApiReturn<List<ProductResponse>>> getAll() {
        List<ProductResponse> response = useCase.getAllEnriched();
        return ResponseEntity.ok(new ApiReturn<>(true, "Products retrieved successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ApiReturn<ProductResponse>> getById(@PathVariable Long id) {
        ProductResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Product retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a product")
    public ResponseEntity<ApiReturn<ProductResponse>> update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        ProductResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Product updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.ok(new ApiReturn<>(true, "Product deleted successfully", null));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update product status")
    public ResponseEntity<ApiReturn<ProductResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        ProductResponse response = mapper.toResponse(useCase.updateStatus(id, status));
        return ResponseEntity.ok(new ApiReturn<>(true, "Product status updated successfully", response));
    }
}
