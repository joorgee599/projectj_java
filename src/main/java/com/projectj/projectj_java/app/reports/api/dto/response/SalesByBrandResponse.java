package com.projectj.projectj_java.app.reports.api.dto.response;

import java.math.BigDecimal;

public record SalesByBrandResponse(
        Long brandId,
        String brandName,
        Long totalQuantity,
        BigDecimal totalRevenue
) {}
