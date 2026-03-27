package com.projectj.projectj_java.app.sales.api.handler;

import com.projectj.projectj_java.app.sales.domain.exception.SaleException;
import com.projectj.projectj_java.config.dto.ErrorResponseDto;
import com.projectj.projectj_java.shared.exception.BaseDomainExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.projectj.projectj_java.app.sales")
public class SaleExceptionHandler extends BaseDomainExceptionHandler {

    @ExceptionHandler(SaleException.class)
    public ResponseEntity<ErrorResponseDto> handleSaleException(SaleException ex) {
        return buildErrorResponse(ex.getMessage(), ex.getStatus());
    }
}
