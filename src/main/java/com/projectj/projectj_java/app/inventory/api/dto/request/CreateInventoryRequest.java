package com.projectj.projectj_java.app.inventory.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateInventoryRequest {

    private String description;

    private String document;

    @NotNull(message = "User ID is required")
    private Long userId;

    private String referenceType;

    private Long referenceId;

    @Valid
    @NotEmpty(message = "At least one detail is required")
    private List<InventoryDetailRequest> details;
}
