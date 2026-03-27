package com.projectj.projectj_java.app.users.api.dto.response;

public record PermissionResponse(
    Long id,
    String name,
    String description,
    String module
) {}
