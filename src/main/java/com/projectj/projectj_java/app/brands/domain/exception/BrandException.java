package com.projectj.projectj_java.app.brands.domain.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BrandException extends RuntimeException {

    private final HttpStatus status;
    private final String message;

    public BrandException(HttpStatus status, String message) {
        super(message);
        this.status = status;
        this.message = message;
    }
}
