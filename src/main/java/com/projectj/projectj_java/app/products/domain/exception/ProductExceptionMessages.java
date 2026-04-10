package com.projectj.projectj_java.app.products.domain.exception;

public enum ProductExceptionMessages {
    PRODUCT_NOT_FOUND("Product not found"),
    PRODUCT_ALREADY_EXISTS("Product code already exists"),
    STOCK_NOT_AVAILABLE("Stock not available for this product"),
    INVALID_IMAGE_FILE("Invalid product image file"),
    IMAGE_STORAGE_ERROR("Could not store product image"),
    UNEXPECTED_ERROR("Unexpected error in product service");

    private final String message;

    ProductExceptionMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
