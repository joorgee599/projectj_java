package com.projectj.projectj_java.app.brands.api.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record BrandResponse(
        Long id,
        String name,
        String description,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
