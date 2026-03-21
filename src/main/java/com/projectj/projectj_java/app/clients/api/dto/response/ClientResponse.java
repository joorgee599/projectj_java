package com.projectj.projectj_java.app.clients.api.dto.response;

import java.time.LocalDateTime;

public record ClientResponse(
    Long id,
    Long userId,
    String name,
    String email,
    String document,
    String phone,
    String address,
    Integer status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
