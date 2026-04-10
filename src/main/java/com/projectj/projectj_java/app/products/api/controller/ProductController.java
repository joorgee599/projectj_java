package com.projectj.projectj_java.app.products.api.controller;

import com.projectj.projectj_java.app.products.api.dto.request.ProductRequest;
import com.projectj.projectj_java.app.products.api.dto.request.UpdateProductRequest;
import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.api.mapper.ProductApiMapper;
import com.projectj.projectj_java.app.products.application.usecase.ProductUseCase;
import com.projectj.projectj_java.shared.response.ApiReturn;
import com.projectj.projectj_java.shared.response.PagedApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Management of products")
public class ProductController {

    private final ProductUseCase useCase;
    private final ProductApiMapper mapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a new product")
    public ResponseEntity<ApiReturn<ProductResponse>> create(
            @Valid @ModelAttribute ProductRequest request,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile
    ) {
        request.normalize();
        try {
            ProductResponse response = (imageFile != null && !imageFile.isEmpty())
                    ? mapper.toResponse(useCase.createWithImage(mapper.toDomain(request), imageFile.getInputStream(), imageFile.getOriginalFilename(), imageFile.getContentType()))
                    : mapper.toResponse(useCase.create(mapper.toDomain(request)));
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiReturn<>(true, "Product created successfully", response));
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid product image file", e);
        }
    }

    @GetMapping("/all")
    @Operation(summary = "List all products without pagination")
    public ResponseEntity<ApiReturn<List<ProductResponse>>> getAllUnpaged() {
        return ResponseEntity.ok(new ApiReturn<>(true, "Products retrieved successfully",
                mapper.toResponseList(useCase.getAllUnpaged())));
    }

    @GetMapping
    @Operation(summary = "List all products")
    public ResponseEntity<PagedApiReturn<ProductResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        PagedApiReturn<ProductResponse> response = PagedApiReturn.ok(
                "Products retrieved successfully",
                useCase.getAll(pageable).map(mapper::toResponse)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ApiReturn<ProductResponse>> getById(@PathVariable Long id) {
        ProductResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Product retrieved successfully", response));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update a product")
    public ResponseEntity<ApiReturn<ProductResponse>> update(
            @PathVariable Long id,
            @Valid @ModelAttribute UpdateProductRequest request,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile
    ) {
        request.normalize();
        try {
            ProductResponse response = (imageFile != null && !imageFile.isEmpty())
                    ? mapper.toResponse(useCase.updateWithImage(id, mapper.toDomain(request), imageFile.getInputStream(), imageFile.getOriginalFilename(), imageFile.getContentType()))
                    : mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
            return ResponseEntity.ok(new ApiReturn<>(true, "Product updated successfully", response));
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid product image file", e);
        }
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
