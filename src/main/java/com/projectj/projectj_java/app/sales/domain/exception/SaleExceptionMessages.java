package com.projectj.projectj_java.app.sales.domain.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SaleExceptionMessages {
    SALE_NOT_FOUND("Sale not found"),
    SALE_ALREADY_CONFIRMED("Sale is already confirmed and cannot be modified"),
    SALE_ALREADY_CANCELLED("Sale is already cancelled"),
    SALE_NOT_PENDING("Sale must be in PENDING state to perform this action"),
    PRODUCT_NOT_FOUND("Product not found with id: "),
    INSUFFICIENT_STOCK("Insufficient stock for product: "),
    SALE_DETAIL_NOT_FOUND("Sale detail not found with id: "),
    CART_EMPTY("Cannot confirm a sale with no items"),
    INVALID_PAYMENT_METHOD("Invalid payment method: ");

    private final String message;
}
