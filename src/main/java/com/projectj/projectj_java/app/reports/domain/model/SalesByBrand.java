package com.projectj.projectj_java.app.reports.domain.model;

import java.math.BigDecimal;

public record SalesByBrand(
        Long brandId,
        String brandName,
        Long totalQuantity,
        BigDecimal totalRevenue
) {}
