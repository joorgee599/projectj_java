package com.projectj.projectj_java.app.clients.api.handler;

import com.projectj.projectj_java.app.clients.domain.exception.ClientException;
import com.projectj.projectj_java.shared.response.ApiReturn;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ClientExceptionHandler {

    @ExceptionHandler(ClientException.class)
    public ResponseEntity<ApiReturn<Void>> handleClientException(ClientException ex) {
        return ResponseEntity
                .status(ex.getStatus())
                .body(new ApiReturn<>(false, ex.getMessage(), null));
    }
}
