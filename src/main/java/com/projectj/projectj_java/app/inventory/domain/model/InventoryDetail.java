package com.projectj.projectj_java.app.inventory.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDetail {
    private Long id;
    private Long inventoryId;
    private Long productId;
    private Long providerId;        // nullable
    private MovementType type;
    private Integer quantity;
    private BigDecimal unitCost;    // nullable for now
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
