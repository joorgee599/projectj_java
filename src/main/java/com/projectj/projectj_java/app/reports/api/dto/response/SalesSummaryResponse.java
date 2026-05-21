package com.projectj.projectj_java.app.reports.api.dto.response;

import java.math.BigDecimal;

public record SalesSummaryResponse(
        Long totalSales,
        BigDecimal totalRevenue,
        BigDecimal averageTicket,
        Long pendingCount,
        Long confirmedCount,
        Long cancelledCount
) {}
