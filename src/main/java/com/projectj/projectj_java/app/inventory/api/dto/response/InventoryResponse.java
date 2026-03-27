package com.projectj.projectj_java.app.inventory.api.dto.response;

import com.projectj.projectj_java.app.inventory.domain.model.InventoryStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record InventoryResponse(
        Long id,
        String description,
        Long userId,
        String document,
        InventoryStatus status,
        String referenceType,
        Long referenceId,
        List<InventoryDetailResponse> details,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
