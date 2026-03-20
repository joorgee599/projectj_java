package com.projectj.projectj_java.app.users.api.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserResponse(
        Long id, 
        String name, 
        String email, 
        Integer status,
        Long roleId,
        String roleName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
