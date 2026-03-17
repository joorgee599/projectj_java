package com.projectj.projectj_java.app.auth.application.service;

import com.projectj.projectj_java.app.auth.api.dto.request.LoginRequest;
import com.projectj.projectj_java.app.auth.api.dto.response.LoginResponse;
import com.projectj.projectj_java.app.auth.api.dto.response.LogoutResponse;
import com.projectj.projectj_java.app.auth.application.usecase.LoginUseCase;
import com.projectj.projectj_java.app.auth.application.usecase.LogoutUseCase;
import com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService implements LoginUseCase, LogoutUseCase {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtils.generateToken(userDetails);

        Set<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .map(auth -> auth.substring(5))
                .collect(Collectors.toSet());

        Set<String> permissions = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> !auth.startsWith("ROLE_"))
                .collect(Collectors.toSet());

        return new LoginResponse(token, userDetails.getUsername(), roles, permissions);
    }

    @Override
    public LogoutResponse logout(String token) {
        if (token == null || token.isEmpty()) {
            throw new IllegalArgumentException("Token is required for logout");
        }
        
        // Agregar token a la blacklist
        tokenBlacklistService.blacklistToken(token);
        
        return new LogoutResponse("Logout successful", true);
    }
}
