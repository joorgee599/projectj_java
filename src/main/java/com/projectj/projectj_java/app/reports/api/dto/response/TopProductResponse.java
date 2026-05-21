package com.projectj.projectj_java.app.reports.api.dto.response;

import java.math.BigDecimal;

public record TopProductResponse(
        Long productId,
        String productName,
        Long totalQuantity,
        BigDecimal totalRevenue
) {}
