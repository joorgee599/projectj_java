package com.projectj.projectj_java.app.users.api.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record UserResponse(
        Long id, 
        String name, 
        String email, 
        Integer status,
        List<Long> roleIds,
        List<String> roleNames,
        List<Long> permissionIds,
        List<String> permissionNames,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
