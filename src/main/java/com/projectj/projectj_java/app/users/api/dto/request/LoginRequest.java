package com.projectj.projectj_java.app.users.api.dto.request;

import lombok.Builder;

@Builder
public record LoginRequest(
        String username,
        String password) {
}
