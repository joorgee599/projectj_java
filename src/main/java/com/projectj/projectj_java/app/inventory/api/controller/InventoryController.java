package com.projectj.projectj_java.app.inventory.api.controller;

import com.projectj.projectj_java.app.inventory.api.dto.request.CreateInventoryRequest;
import com.projectj.projectj_java.app.inventory.api.dto.request.UpdateInventoryRequest;
import com.projectj.projectj_java.app.inventory.api.dto.response.InventoryResponse;
import com.projectj.projectj_java.app.inventory.api.mapper.InventoryApiMapper;
import com.projectj.projectj_java.app.inventory.application.usecase.InventoryUseCase;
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
@RequestMapping("/api/v1/inventories")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Management of inventory movements")
public class InventoryController {

    private final InventoryUseCase useCase;
    private final InventoryApiMapper mapper;

    @PostMapping
    @Operation(summary = "Create a new inventory movement")
    public ResponseEntity<ApiReturn<InventoryResponse>> create(@Valid @RequestBody CreateInventoryRequest request) {
        InventoryResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Inventory created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List inventory movements paginated")
    public ResponseEntity<PagedApiReturn<InventoryResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var paged = useCase.getAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")));
        return ResponseEntity.ok(PagedApiReturn.ok("Inventories retrieved successfully",
                paged.map(mapper::toResponse)));
    }

    @GetMapping("/all")
    @Operation(summary = "List all inventory movements unpaged")
    public ResponseEntity<ApiReturn<List<InventoryResponse>>> getAll() {
        List<InventoryResponse> response = mapper.toResponseList(useCase.getAll());
        return ResponseEntity.ok(new ApiReturn<>(true, "Inventories retrieved successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get inventory movement by ID")
    public ResponseEntity<ApiReturn<InventoryResponse>> getById(@PathVariable Long id) {
        InventoryResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Inventory retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an inventory movement")
    public ResponseEntity<ApiReturn<InventoryResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateInventoryRequest request) {
        InventoryResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Inventory updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an inventory movement")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.ok(new ApiReturn<>(true, "Inventory deleted successfully", null));
    }

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Confirm an inventory movement and apply stock changes")
    public ResponseEntity<ApiReturn<InventoryResponse>> confirm(@PathVariable Long id) {
        InventoryResponse response = mapper.toResponse(useCase.confirm(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Inventory confirmed successfully", response));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel an inventory movement and reverse stock changes if confirmed")
    public ResponseEntity<ApiReturn<InventoryResponse>> cancel(@PathVariable Long id) {
        InventoryResponse response = mapper.toResponse(useCase.cancel(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Inventory cancelled successfully", response));
    }
}
