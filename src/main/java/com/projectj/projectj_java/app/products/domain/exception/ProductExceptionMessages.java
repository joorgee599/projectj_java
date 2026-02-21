package com.projectj.projectj_java.app.products.domain.exception;

public enum ProductExceptionMessages {
    PRODUCT_NOT_FOUND("Product not found"),
    STOCK_NOT_AVAILABLE("Stock not available for this product"),
    UNEXPECTED_ERROR("Unexpected error in product service");

    private final String message;

    ProductExceptionMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
