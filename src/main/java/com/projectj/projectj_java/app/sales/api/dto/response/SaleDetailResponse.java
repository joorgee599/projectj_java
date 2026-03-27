package com.projectj.projectj_java.app.sales.api.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record SaleDetailResponse(
        Long id,
        Long saleId,
        Long productId,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
