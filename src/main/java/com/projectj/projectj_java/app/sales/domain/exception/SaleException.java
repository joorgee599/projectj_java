package com.projectj.projectj_java.app.sales.domain.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class SaleException extends RuntimeException {
    private final HttpStatus status;

    public SaleException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
