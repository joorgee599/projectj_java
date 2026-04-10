package com.projectj.projectj_java.app.brands.api.handler;

import com.projectj.projectj_java.app.brands.domain.exception.BrandException;
import com.projectj.projectj_java.config.dto.ErrorResponseDto;
import com.projectj.projectj_java.shared.exception.BaseDomainExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.projectj.projectj_java.app.brands")
public class BrandExceptionHandler extends BaseDomainExceptionHandler {

    @ExceptionHandler(BrandException.class)
    public ResponseEntity<ErrorResponseDto> handleBrandException(BrandException ex) {
        return buildErrorResponse(ex.getMessage(), ex.getStatus());
    }
}
