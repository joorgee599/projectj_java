package com.projectj.projectj_java.app.products.api.controller;

import com.projectj.projectj_java.app.products.api.dto.request.ProductRequest;
import com.projectj.projectj_java.app.products.api.dto.request.UpdateProductRequest;
import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.api.mapper.ProductApiMapper;
import com.projectj.projectj_java.app.products.application.usecase.ProductUseCase;
import com.projectj.projectj_java.app.products.infrastructure.storage.ProductImageStorageService;
import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.shared.response.ApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Management of products")
public class ProductController {

    private final ProductUseCase useCase;
    private final ProductApiMapper mapper;
    private final ProductImageStorageService productImageStorageService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new product")
    public ResponseEntity<ApiReturn<ProductResponse>> create(@Valid @RequestBody ProductRequest request) {
        normalize(request);
        ProductResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Product created successfully", response));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a new product with optional image upload")
    public ResponseEntity<ApiReturn<ProductResponse>> createMultipart(
            @Valid @ModelAttribute ProductRequest request,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile
    ) {
        String storedPath = null;
        try {
            normalize(request);
            if (productImageStorageService.hasFile(imageFile)) {
                storedPath = productImageStorageService.store(imageFile);
                request.setImage(buildAbsoluteImageUrl(storedPath));
            }

            ProductResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiReturn<>(true, "Product created successfully", response));
        } catch (RuntimeException exception) {
            if (storedPath != null) {
                productImageStorageService.deleteByPublicPath(storedPath);
            }
            throw exception;
        }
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

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update a product")
    public ResponseEntity<ApiReturn<ProductResponse>> update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        normalize(request);
        ProductResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Product updated successfully", response));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update a product with optional image upload")
    public ResponseEntity<ApiReturn<ProductResponse>> updateMultipart(
            @PathVariable Long id,
            @Valid @ModelAttribute UpdateProductRequest request,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile
    ) {
        String storedPath = null;
        String previousImageUrl = null;
        try {
            normalize(request);
            if (productImageStorageService.hasFile(imageFile)) {
                Product existingProduct = useCase.getById(id);
                previousImageUrl = existingProduct.getImage();
                storedPath = productImageStorageService.store(imageFile);
                request.setImage(buildAbsoluteImageUrl(storedPath));
            }

            ProductResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
            if (previousImageUrl != null) {
                productImageStorageService.deleteByUrl(previousImageUrl);
            }
            return ResponseEntity.ok(new ApiReturn<>(true, "Product updated successfully", response));
        } catch (RuntimeException exception) {
            if (storedPath != null) {
                productImageStorageService.deleteByPublicPath(storedPath);
            }
            throw exception;
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        Product existingProduct = useCase.getById(id);
        useCase.delete(id);
        productImageStorageService.deleteByUrl(existingProduct.getImage());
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

    private void normalize(ProductRequest request) {
        request.setName(trimToNull(request.getName()));
        request.setDescription(trimToNull(request.getDescription()));
        request.setCode(trimToNull(request.getCode()));
        request.setImage(trimToNull(request.getImage()));
    }

    private void normalize(UpdateProductRequest request) {
        request.setName(trimToNull(request.getName()));
        request.setDescription(trimToNull(request.getDescription()));
        request.setCode(trimToNull(request.getCode()));
        request.setImage(trimToNull(request.getImage()));
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String buildAbsoluteImageUrl(String publicPath) {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(publicPath)
                .toUriString();
    }
}
