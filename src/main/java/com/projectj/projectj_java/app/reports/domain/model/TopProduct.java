package com.projectj.projectj_java.app.reports.domain.model;

import java.math.BigDecimal;

public record TopProduct(
        Long productId,
        String productName,
        Long totalQuantity,
        BigDecimal totalRevenue
) {}
