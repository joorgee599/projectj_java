package com.projectj.projectj_java.app.reports.domain.model;

import java.math.BigDecimal;

public record SalesByCategory(
        Long categoryId,
        String categoryName,
        Long totalQuantity,
        BigDecimal totalRevenue
) {}
