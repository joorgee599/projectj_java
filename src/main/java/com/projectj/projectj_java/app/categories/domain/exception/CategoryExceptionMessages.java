package com.projectj.projectj_java.app.categories.domain.exception;

public enum CategoryExceptionMessages {
    CATEGORY_NOT_FOUND("Category not found"),
    CATEGORY_ALREADY_EXISTS("Category name already exists"),
    UNEXPECTED_ERROR("Unexpected error in category service");

    private final String message;

    CategoryExceptionMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
