package com.projectj.projectj_java.app.auth.api.controller;

import com.projectj.projectj_java.app.auth.api.dto.request.LoginRequest;
import com.projectj.projectj_java.app.auth.api.dto.response.LoginResponse;
import com.projectj.projectj_java.app.auth.api.dto.response.LogoutResponse;
import com.projectj.projectj_java.app.auth.application.usecase.LoginUseCase;
import com.projectj.projectj_java.app.auth.application.usecase.LogoutUseCase;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final LogoutUseCase logoutUseCase;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(loginUseCase.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest()
                    .body(new LogoutResponse("Missing or invalid authorization token", false));
        }
        
        String token = authHeader.substring(7);
        return ResponseEntity.ok(logoutUseCase.logout(token));
    }
}
