package com.projectj.projectj_java.app.clients.api.controller;

import com.projectj.projectj_java.app.clients.api.dto.request.ClientRequest;
import com.projectj.projectj_java.app.clients.api.dto.request.UpdateClientRequest;
import com.projectj.projectj_java.app.clients.api.dto.response.ClientResponse;
import com.projectj.projectj_java.app.clients.api.mapper.ClientApiMapper;
import com.projectj.projectj_java.app.clients.application.usecase.ClientUseCase;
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
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Management of clients - creates a linked User automatically")
public class ClientController {

    private final ClientUseCase useCase;
    private final ClientApiMapper mapper;

    @PostMapping
    @Operation(summary = "Create a new client (auto-creates a linked User with CLIENT role)")
    public ResponseEntity<ApiReturn<ClientResponse>> create(@Valid @RequestBody ClientRequest request) {
        ClientResponse response = mapper.toResponse(
                useCase.create(mapper.toDomain(request), request.temporaryPassword()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiReturn<>(true, "Client created successfully", response));
    }

    @GetMapping("/all")
    @Operation(summary = "List all active clients without pagination")
    public ResponseEntity<ApiReturn<List<ClientResponse>>> getAllActive() {
        List<ClientResponse> response = mapper.toResponseList(useCase.getAllActive());
        return ResponseEntity.ok(new ApiReturn<>(true, "Clients retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all clients")
    public ResponseEntity<PagedApiReturn<ClientResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id"));
        PagedApiReturn<ClientResponse> response = PagedApiReturn.ok(
                "Clients retrieved successfully",
                useCase.getAll(pageable).map(mapper::toResponse)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get client by ID")
    public ResponseEntity<ApiReturn<ClientResponse>> getById(@PathVariable Long id) {
        ClientResponse response = mapper.toResponse(useCase.getById(id));
        return ResponseEntity.ok(new ApiReturn<>(true, "Client retrieved successfully", response));
    }

    @GetMapping("/by-email")
    @Operation(summary = "Get client by email")
    public ResponseEntity<ApiReturn<ClientResponse>> getByEmail(@RequestParam String email) {
        ClientResponse response = mapper.toResponse(useCase.getByEmail(email));
        return ResponseEntity.ok(new ApiReturn<>(true, "Client retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a client (also updates linked User email/name)")
    public ResponseEntity<ApiReturn<ClientResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateClientRequest request) {
        ClientResponse response = mapper.toResponse(useCase.update(id, mapper.toDomain(request)));
        return ResponseEntity.ok(new ApiReturn<>(true, "Client updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a client and its linked user")
    public ResponseEntity<ApiReturn<Void>> delete(@PathVariable Long id) {
        useCase.delete(id);
        return ResponseEntity.ok(new ApiReturn<>(true, "Client archived successfully", null));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update client status (1=Active, 0=Inactive)")
    public ResponseEntity<ApiReturn<ClientResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        ClientResponse response = mapper.toResponse(useCase.updateStatus(id, status));
        return ResponseEntity.ok(new ApiReturn<>(true, "Client status updated successfully", response));
    }
}
