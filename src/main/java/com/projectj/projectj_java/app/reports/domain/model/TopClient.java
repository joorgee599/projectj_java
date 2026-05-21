package com.projectj.projectj_java.app.reports.domain.model;

import java.math.BigDecimal;

public record TopClient(
        Long clientId,
        String clientName,
        String clientEmail,
        Long purchaseCount,
        BigDecimal totalSpent
) {}
