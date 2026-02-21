package com.projectj.projectj_java.app.brands.domain.exception;

public enum BrandExceptionMessages {
    BRAND_NOT_FOUND("Brand not found"),
    UNEXPECTED_ERROR("Unexpected error in brand service");

    private final String message;

    BrandExceptionMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
