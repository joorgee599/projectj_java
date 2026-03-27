package com.projectj.projectj_java.app.inventory.api.dto.response;

import com.projectj.projectj_java.app.inventory.domain.model.MovementType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record InventoryDetailResponse(
        Long id,
        Long inventoryId,
        Long productId,
        Long providerId,
        MovementType type,
        Integer quantity,
        BigDecimal unitCost,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
