package com.projectj.projectj_java.app.inventory.infrastructure.external.adapter;

import com.projectj.projectj_java.app.inventory.domain.model.ProductStockInfo;
import com.projectj.projectj_java.app.inventory.domain.port.out.ProductStockPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Null/fallback implementation of ProductStockPort.
 * Used when the products module is unavailable (e.g. testing, standalone mode).
 */
@Profile("!microservice & !monolith")
@Component
public class ProductNullStockAdapter implements ProductStockPort {

    @Override
    public Optional<ProductStockInfo> findById(Long productId) {
        return Optional.empty();
    }

    @Override
    public void updateStock(Long productId, int newStock) {
        // no-op fallback
    }
}
