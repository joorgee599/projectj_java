package com.projectj.projectj_java.app.reports.api.dto.response;

import java.math.BigDecimal;

public record RevenueTimePointResponse(
        String period,
        BigDecimal revenue,
        Long salesCount
) {}
