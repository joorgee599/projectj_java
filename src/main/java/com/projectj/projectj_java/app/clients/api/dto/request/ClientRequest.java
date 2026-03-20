package com.projectj.projectj_java.app.clients.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClientRequest(
    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    String email,

    @NotBlank(message = "Document is required")
    String document,

    @NotBlank(message = "Phone is required")
    String phone,

    @NotBlank(message = "Address is required")
    String address,

    @NotBlank(message = "Temporary password is required")
    String temporaryPassword
) {}
