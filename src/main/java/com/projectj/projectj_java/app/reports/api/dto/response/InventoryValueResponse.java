package com.projectj.projectj_java.app.reports.api.dto.response;

import java.math.BigDecimal;

public record InventoryValueResponse(
        Long totalProducts,
        Long totalUnits,
        BigDecimal totalValue,
        Long lowStockCount,
        Long outOfStockCount
) {}
