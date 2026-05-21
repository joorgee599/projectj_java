package com.projectj.projectj_java.app.reports.api.dto.response;

import java.math.BigDecimal;

public record SalesByCategoryResponse(
        Long categoryId,
        String categoryName,
        Long totalQuantity,
        BigDecimal totalRevenue
) {}
