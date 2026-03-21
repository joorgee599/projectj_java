package com.projectj.projectj_java.app.clients.domain.model;

import com.projectj.projectj_java.app.users.domain.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    private Long id;
    private Long userId;
    private String name;
    private String email;
    private String document;
    private String phone;
    private String address;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Optional: User relationship for fetching
    private User user;
}
