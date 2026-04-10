package com.projectj.projectj_java.app.categories.api.handler;

import com.projectj.projectj_java.app.categories.domain.exception.CategoryException;
import com.projectj.projectj_java.config.dto.ErrorResponseDto;
import com.projectj.projectj_java.shared.exception.BaseDomainExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.projectj.projectj_java.app.categories")
public class CategoryExceptionHandler extends BaseDomainExceptionHandler {

    @ExceptionHandler(CategoryException.class)
    public ResponseEntity<ErrorResponseDto> handleCategoryException(CategoryException ex) {
        return buildErrorResponse(ex.getMessage(), ex.getStatus());
    }
}
