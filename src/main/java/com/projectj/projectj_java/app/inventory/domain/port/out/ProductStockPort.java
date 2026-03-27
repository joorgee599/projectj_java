package com.projectj.projectj_java.app.inventory.domain.port.out;

import com.projectj.projectj_java.app.inventory.domain.model.ProductStockInfo;

import java.util.Optional;

/**
 * Port owned by the inventory module:
 * defines what inventory needs from the products module.
 * Implemented by ProductStockAdapter in infrastructure/adapter/external.
 */
public interface ProductStockPort {
    Optional<ProductStockInfo> findById(Long productId);
    void updateStock(Long productId, int newStock);
}
