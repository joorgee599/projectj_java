package com.projectj.projectj_java.app.reports.domain.model;

import java.math.BigDecimal;

public record RevenueTimePoint(
        String period,
        BigDecimal revenue,
        Long salesCount
) {}
