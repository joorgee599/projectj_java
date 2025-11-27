package com.projectj.projectj_java.app.users.infrastructure.dto;

import java.io.Serializable;

public record UserDto(
        String id,
        String username,
        String email

) implements Serializable {
}
