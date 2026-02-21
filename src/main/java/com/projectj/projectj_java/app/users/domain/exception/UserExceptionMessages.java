package com.projectj.projectj_java.app.users.domain.exception;

public enum UserExceptionMessages {
    USER_NOT_FOUND("User not found"),
    EMAIL_ALREADY_EXISTS("Email already exists"),
    UNEXPECTED_ERROR("Unexpected error in user service");

    private final String message;

    UserExceptionMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
