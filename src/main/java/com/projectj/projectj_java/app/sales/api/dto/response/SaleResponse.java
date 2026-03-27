package com.projectj.projectj_java.app.sales.api.dto.response;

import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Builder
public record SaleResponse(
        Long id,
        Long clientId,
        Long userId,
        BigDecimal totalAmount,
        String paymentMethod,
        String description,
        SaleStatus status,
        List<SaleDetailResponse> details,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
