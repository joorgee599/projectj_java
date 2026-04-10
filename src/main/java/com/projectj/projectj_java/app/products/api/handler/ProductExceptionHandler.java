package com.projectj.projectj_java.app.products.api.handler;

import com.projectj.projectj_java.app.products.domain.exception.ProductException;
import com.projectj.projectj_java.config.dto.ErrorResponseDto;
import com.projectj.projectj_java.shared.exception.BaseDomainExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.projectj.projectj_java.app.products")
public class ProductExceptionHandler extends BaseDomainExceptionHandler {

    @ExceptionHandler(ProductException.class)
    public ResponseEntity<ErrorResponseDto> handleProductException(ProductException ex) {
        return buildErrorResponse(ex.getMessage(), ex.getStatus());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
        return buildErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
