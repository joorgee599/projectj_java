package com.projectj.projectj_java.app.providers.api.handler;

import com.projectj.projectj_java.app.providers.domain.exception.ProviderException;
import com.projectj.projectj_java.config.dto.ErrorResponseDto;
import com.projectj.projectj_java.shared.exception.BaseDomainExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.projectj.projectj_java.app.providers")
public class ProviderExceptionHandler extends BaseDomainExceptionHandler {

    @ExceptionHandler(ProviderException.class)
    public ResponseEntity<ErrorResponseDto> handleProviderException(ProviderException ex) {
        return buildErrorResponse(ex.getMessage(), ex.getStatus());
    }
}