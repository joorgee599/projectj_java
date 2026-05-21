package com.projectj.projectj_java.app.reports.domain.model;

import java.math.BigDecimal;

public record SalesSummary(
        Long totalSales,
        BigDecimal totalRevenue,
        BigDecimal averageTicket,
        Long pendingCount,
        Long confirmedCount,
        Long cancelledCount
) {}
