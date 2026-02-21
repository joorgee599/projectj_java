package com.projectj.projectj_java.shared.exception;

import com.projectj.projectj_java.config.dto.ErrorResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;

public abstract class BaseDomainExceptionHandler {

    protected ResponseEntity<ErrorResponseDto> buildErrorResponse(
            String message,
            HttpStatus status) {
        return buildErrorResponse(message, null, status);
    }

    protected ResponseEntity<ErrorResponseDto> buildErrorResponse(
            String message,
            List<String> details,
            HttpStatus status) {

        ErrorResponseDto error = ErrorResponseDto.builder()
                .status(status.value())
                .message(message)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(error, status);
    }
}
