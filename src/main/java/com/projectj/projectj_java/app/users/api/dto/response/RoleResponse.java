package com.projectj.projectj_java.app.users.api.dto.response;

import java.util.Set;

public record RoleResponse(
    Long id,
    String name,
    String description,
    Set<PermissionResponse> permissions
) {}
