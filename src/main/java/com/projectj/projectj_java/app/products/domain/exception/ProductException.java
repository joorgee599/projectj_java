package com.projectj.projectj_java.app.products.domain.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ProductException extends RuntimeException {

    private final HttpStatus status;
    private final String message;

    public ProductException(HttpStatus status, String message) {
        super(message);
        this.status = status;
        this.message = message;
    }
}
