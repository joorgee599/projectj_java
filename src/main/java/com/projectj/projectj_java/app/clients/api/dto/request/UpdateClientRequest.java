package com.projectj.projectj_java.app.clients.api.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateClientRequest {
    private String name;

    @Email(message = "Email must be a valid email address")
    private String email;

    private String document;
    private String phone;
    private String address;
    private Integer status;
}
