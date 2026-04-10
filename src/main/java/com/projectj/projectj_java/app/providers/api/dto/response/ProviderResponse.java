package com.projectj.projectj_java.app.providers.api.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ProviderResponse(
        Long id,
        String name,
        String contactName,
        String email,
        String phone,
        String address,
        String description,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
