package com.projectj.projectj_java.app.users.domain.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AuthException extends RuntimeException {

    private final HttpStatus status;
    private final String message;

    public AuthException(HttpStatus status, String message) {
        super(message);
        this.status = status;
        this.message = message;
    }
}
