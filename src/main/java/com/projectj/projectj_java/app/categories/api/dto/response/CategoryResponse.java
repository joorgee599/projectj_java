package com.projectj.projectj_java.app.categories.api.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CategoryResponse(
        Long id,
        String name,
        String description,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
