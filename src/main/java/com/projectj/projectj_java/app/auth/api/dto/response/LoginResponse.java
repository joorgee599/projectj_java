package com.projectj.projectj_java.app.auth.api.dto.response;

import java.util.Set;

public record LoginResponse(
        String token,
        String email,
        Set<String> roles,
        Set<String> permissions) {
}
