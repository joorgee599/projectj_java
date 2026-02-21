package com.projectj.projectj_java.app.users.application.service;

import com.projectj.projectj_java.app.users.domain.exception.AuthException;
import com.projectj.projectj_java.app.users.domain.exception.AuthExceptionMessages;
import com.projectj.projectj_java.app.users.application.usecase.AuthUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {

    @Override
    public void login() {
        try {
            // Login implementation (placeholder)
        } catch (Exception e) {
            throw new AuthException(
                    HttpStatus.UNAUTHORIZED,
                    AuthExceptionMessages.INVALID_CREDENTIALS.getMessage());
        }
    }
}
