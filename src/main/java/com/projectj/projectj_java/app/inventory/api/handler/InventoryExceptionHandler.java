package com.projectj.projectj_java.app.inventory.api.handler;

import com.projectj.projectj_java.app.inventory.domain.exception.InventoryException;
import com.projectj.projectj_java.config.dto.ErrorResponseDto;
import com.projectj.projectj_java.shared.exception.BaseDomainExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.projectj.projectj_java.app.inventory")
public class InventoryExceptionHandler extends BaseDomainExceptionHandler {

    @ExceptionHandler(InventoryException.class)
    public ResponseEntity<ErrorResponseDto> handleInventoryException(InventoryException ex) {
        return buildErrorResponse(ex.getMessage(), ex.getStatus());
    }
}
