package com.projectj.projectj_java.app.sales.api.controller;

import com.projectj.projectj_java.app.sales.api.dto.request.CreateSaleRequest;
import com.projectj.projectj_java.app.sales.api.dto.request.SaleDetailRequest;
import com.projectj.projectj_java.app.sales.api.dto.request.UpdateSaleRequest;
import com.projectj.projectj_java.app.sales.api.dto.response.SaleResponse;
import com.projectj.projectj_java.app.sales.api.mapper.SaleApiMapper;
import com.projectj.projectj_java.app.sales.application.usecase.SaleUseCase;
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
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
@Tag(name = "Sales", description = "Management of sales and shopping cart")
public class SaleController {

    private final SaleUseCase useCase;
    private final SaleApiMapper mapper;

    // ---- Admin CRUD ----

    @PostMapping
    @Operation(summary = "Create a new sale")
    public ResponseEntity<ApiReturn<SaleResponse>> create(@Valid @RequestBody CreateSaleRequest request) {
        SaleResponse response = mapper.toResponse(useCase.create(mapper.toDomain(request)));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Sale created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List sales paginated")
    public ResponseEntity<PagedApiReturn<SaleResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var paged = useCase.getAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")));
        return ResponseEntity.ok(PagedApiReturn.ok("Sales retrieved successfully",
                paged.map(mapper::toResponse)));
    }

    @GetMapping("/all")
    @Operation(summary = "List all sales unpaged")
    public ResponseEntity<ApiReturn<List<SaleResponse>>> getAll() {
        List<SaleResponse> response = mapper.toResponseList(useCase.getAll());
        return ResponseEntity.ok(new ApiReturn<>(true, "Sales retrieved successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sale by ID")
    public ResponseEntity<ApiReturn<SaleResponse>> getById(@PathVariable Long id) {
        SaleResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Sale retrieved successfully", response));
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Get all sales for a client")
    public ResponseEntity<ApiReturn<List<SaleResponse>>> getByClientId(@PathVariable Long clientId) {
        List<SaleResponse> response = mapper.toResponseList(useCase.getByClientId(clientId));
        return ResponseEntity.ok(new ApiReturn<>(true, "Sales retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a sale (only if PENDING)")
    public ResponseEntity<ApiReturn<SaleResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSaleRequest request) {
        SaleResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Sale updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a sale (only if PENDING)")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.ok(new ApiReturn<>(true, "Sale deleted successfully", null));
    }

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Confirm sale and deduct stock from inventory")
    public ResponseEntity<ApiReturn<SaleResponse>> confirm(@PathVariable Long id) {
        SaleResponse response = mapper.toResponse(useCase.confirm(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Sale confirmed successfully", response));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel sale and restore stock if it was confirmed")
    public ResponseEntity<ApiReturn<SaleResponse>> cancel(@PathVariable Long id) {
        SaleResponse response = mapper.toResponse(useCase.cancel(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Sale cancelled successfully", response));
    }

    // ---- Cart operations ----

    @GetMapping("/cart/current")
    @Operation(summary = "Get the active cart (PENDING sale) for a client without creating a new one")
    public ResponseEntity<ApiReturn<SaleResponse>> getCurrentCart(@RequestParam Long clientId) {
        return useCase.getCurrentCart(clientId)
                .map(mapper::toResponse)
                .map(response -> ResponseEntity.ok(new ApiReturn<>(true, "Cart retrieved successfully", response)))
                .orElseGet(() -> ResponseEntity.ok(new ApiReturn<>(true, "No active cart found", null)));
    }

    @GetMapping("/cart")
    @Operation(summary = "Get or create the active cart (PENDING sale) for a client")
    public ResponseEntity<ApiReturn<SaleResponse>> getOrCreateCart(
            @RequestParam Long clientId,
            @RequestParam Long userId) {
        SaleResponse response = mapper.toResponse(useCase.getOrCreateCart(clientId, userId));
        return ResponseEntity.ok(new ApiReturn<>(true, "Cart retrieved successfully", response));
    }

    @PostMapping("/{saleId}/items")
    @Operation(summary = "Add item to sale/cart (merges if product already exists)")
    public ResponseEntity<ApiReturn<SaleResponse>> addItem(
            @PathVariable Long saleId,
            @Valid @RequestBody SaleDetailRequest request) {
        SaleResponse response = mapper.toResponse(useCase.addItem(saleId, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Item added successfully", response));
    }

    @PatchMapping("/{saleId}/items/{detailId}")
    @Operation(summary = "Update item quantity (quantity=0 removes the item)")
    public ResponseEntity<ApiReturn<SaleResponse>> updateItem(
            @PathVariable Long saleId,
            @PathVariable Long detailId,
            @RequestParam Integer quantity) {
        SaleResponse response = mapper.toResponse(useCase.updateItem(saleId, detailId, quantity));
        return ResponseEntity.ok(new ApiReturn<>(true, "Item updated successfully", response));
    }

    @DeleteMapping("/{saleId}/items/{detailId}")
    @Operation(summary = "Remove item from sale/cart")
    public ResponseEntity<ApiReturn<SaleResponse>> removeItem(
            @PathVariable Long saleId,
            @PathVariable Long detailId) {
        SaleResponse response = mapper.toResponse(useCase.removeItem(saleId, detailId));
        return ResponseEntity.ok(new ApiReturn<>(true, "Item removed successfully", response));
    }
}
