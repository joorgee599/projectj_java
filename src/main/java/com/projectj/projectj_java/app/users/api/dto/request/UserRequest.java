package com.projectj.projectj_java.app.users.api.dto.request;

import lombok.Builder;

@Builder
public record UserRequest(String name, String email, String password) {
}
