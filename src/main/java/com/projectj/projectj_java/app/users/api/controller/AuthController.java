package com.projectj.projectj_java.app.users.api.controller;

import com.projectj.projectj_java.app.users.application.usecase.AuthUseCase;
import com.projectj.projectj_java.app.users.api.dto.request.LoginRequest;
import com.projectj.projectj_java.app.users.api.dto.response.LoginResponse;
import com.projectj.projectj_java.shared.response.ApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth API", description = "Authentication and authorization operations.")
public class AuthController {

        private final AuthUseCase authUseCase;

        @Operation(summary = "Login", description = "Authenticates a user and returns a token.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Login successful."),
                        @ApiResponse(responseCode = "401", description = "Unauthorized."),
                        @ApiResponse(responseCode = "500", description = "Internal server error.")
        })
        @PostMapping("/login")
        public ResponseEntity<ApiReturn<LoginResponse>> login(@RequestBody LoginRequest loginRequest) {
                authUseCase.login();

                LoginResponse response = new LoginResponse("placeholder-token", "Login successful");

                return ResponseEntity.ok(ApiReturn.ok(
                                "Authentication successful",
                                response));
        }
}
