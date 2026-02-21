package com.projectj.projectj_java.app.categories.domain.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CategoryException extends RuntimeException {

    private final HttpStatus status;
    private final String message;

    public CategoryException(HttpStatus status, String message) {
        super(message);
        this.status = status;
        this.message = message;
    }
}
