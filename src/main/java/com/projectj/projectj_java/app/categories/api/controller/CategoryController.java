package com.projectj.projectj_java.app.categories.api.controller;

import com.projectj.projectj_java.app.categories.api.dto.request.CategoryRequest;
import com.projectj.projectj_java.app.categories.api.dto.request.UpdateCategoryRequest;
import com.projectj.projectj_java.app.categories.api.dto.response.CategoryResponse;
import com.projectj.projectj_java.app.categories.api.mapper.CategoryApiMapper;
import com.projectj.projectj_java.app.categories.application.usecase.CategoryUseCase;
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
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Management of categories")
public class CategoryController {

    private final CategoryUseCase useCase;
    private final CategoryApiMapper mapper;

    @PostMapping
    @Operation(summary = "Create a new category")
    public ResponseEntity<ApiReturn<CategoryResponse>> create(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Category created successfully", response));
    }

    @GetMapping("/all")
    @Operation(summary = "List all active categories without pagination")
    public ResponseEntity<ApiReturn<List<CategoryResponse>>> getAllActive() {
        List<CategoryResponse> response = mapper.toResponseList(useCase.getAllActive());
        return ResponseEntity.ok(new ApiReturn<>(true, "Categories retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all categories")
    public ResponseEntity<PagedApiReturn<CategoryResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        PagedApiReturn<CategoryResponse> response = PagedApiReturn.ok(
                "Categories retrieved successfully",
                useCase.getAll(pageable).map(mapper::toResponse)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiReturn<CategoryResponse>> getById(@PathVariable Long id) {
        CategoryResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Category retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a category")
    public ResponseEntity<ApiReturn<CategoryResponse>> update(@PathVariable Long id, @Valid @RequestBody UpdateCategoryRequest request) {
        CategoryResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Category updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a category")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.ok(new ApiReturn<>(true, "Category deleted successfully", null));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update category status")
    public ResponseEntity<ApiReturn<CategoryResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        CategoryResponse response = mapper.toResponse(useCase.updateStatus(id, status));
        return ResponseEntity.ok(new ApiReturn<>(true, "Category status updated successfully", response));
    }
}
