package com.projectj.projectj_java.app.products.api.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record ProductResponse(
        Long id,
        String name,
        String description,
        String code,
        BigDecimal price,
        String image,
        Long categoryId,
        String categoryName,
        Long brandId,
        String brandName,
        Integer status,
        Integer stock,
        Integer minStock,
        Integer maxStock,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
