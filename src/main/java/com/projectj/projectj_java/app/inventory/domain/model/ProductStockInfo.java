package com.projectj.projectj_java.app.inventory.domain.model;

/**
 * Inventory's own view of a Product — only the fields inventory needs.
 * This record is owned by the inventory module to avoid coupling to
 * products/domain/model/Product.java.
 */
public record ProductStockInfo(Long id, String name, Integer stock, Integer minStock, Integer maxStock) {}
