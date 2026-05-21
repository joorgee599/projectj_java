package com.projectj.projectj_java.app.reports.api.dto.response;

import java.math.BigDecimal;

public record TopClientResponse(
        Long clientId,
        String clientName,
        String clientEmail,
        Long purchaseCount,
        BigDecimal totalSpent
) {}
