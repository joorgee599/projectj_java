package com.projectj.projectj_java.app.users.api.handler;

import com.projectj.projectj_java.app.users.domain.exception.UserException;
import com.projectj.projectj_java.config.dto.ErrorResponseDto;
import com.projectj.projectj_java.shared.exception.BaseDomainExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.projectj.projectj_java.app.users.api.controller")
public class UserExceptionHandler extends BaseDomainExceptionHandler {

    @ExceptionHandler(UserException.class)
    public ResponseEntity<ErrorResponseDto> handleUserException(UserException ex) {
        return buildErrorResponse(
                ex.getMessage(),
                ex.getStatus());
    }
}
