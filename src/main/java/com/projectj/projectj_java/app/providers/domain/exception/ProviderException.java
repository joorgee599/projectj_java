package com.projectj.projectj_java.app.providers.domain.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ProviderException extends RuntimeException {
    private final HttpStatus status;

    public ProviderException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
