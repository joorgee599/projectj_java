package com.projectj.projectj_java.app.inventory.api.dto.request;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateInventoryRequest {

    private String description;

    private String document;

    private Long userId;

    private String referenceType;

    private Long referenceId;

    @Valid
    private List<InventoryDetailRequest> details;
}
