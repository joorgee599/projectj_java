package com.projectj.projectj_java.app.inventory.domain.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InventoryExceptionMessages {
    INVENTORY_NOT_FOUND("Inventory not found"),
    INVENTORY_ALREADY_CONFIRMED("Inventory is already confirmed and cannot be modified"),
    INVENTORY_ALREADY_CANCELLED("Inventory is already cancelled"),
    INSUFFICIENT_STOCK("Insufficient stock for product: "),
    EXCEEDS_MAX_STOCK("Entry quantity would exceed maximum stock for product: "),
    PRODUCT_NOT_FOUND("Product not found with id: "),
    INVALID_QUANTITY("Quantity must be greater than zero"),
    UNEXPECTED_ERROR("An unexpected error occurred in inventory");

    private final String message;
}
