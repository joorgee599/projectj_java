package com.projectj.projectj_java.app.inventory.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {
    private Long id;
    private String description;
    private Long userId;
    private String document;
    private InventoryStatus status;
    private String referenceType;   // nullable: e.g. "SALE", "PURCHASE"
    private Long referenceId;       // nullable: FK to sale/purchase
    private List<InventoryDetail> details;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
