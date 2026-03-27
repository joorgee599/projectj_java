package com.projectj.projectj_java.app.users.api.dto.request;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    
    private String name;
    
    @Email(message = "Email must be valid")
    private String email;
    
    private String password;
    
    private Set<Long> roleIds;
    
    private Set<Long> permissionIds;
    
    private Integer status;
}
