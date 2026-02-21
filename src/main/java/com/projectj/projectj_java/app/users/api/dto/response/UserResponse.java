package com.projectj.projectj_java.app.users.api.dto.response;

import lombok.Builder;

@Builder
public record UserResponse(Long id, String name, String email) {
}
