package com.projectj.projectj_java.app.reports.domain.model;

import java.math.BigDecimal;

public record InventoryValue(
        Long totalProducts,
        Long totalUnits,
        BigDecimal totalValue,
        Long lowStockCount,
        Long outOfStockCount
) {}
