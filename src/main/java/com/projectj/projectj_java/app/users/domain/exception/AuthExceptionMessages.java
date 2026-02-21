package com.projectj.projectj_java.app.users.domain.exception;

public enum AuthExceptionMessages {
    INVALID_CREDENTIALS("Invalid credentials"),
    USER_NOT_FOUND("User not found"),
    UNEXPECTED_ERROR("Unexpected error during authentication");

    private final String message;

    AuthExceptionMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
