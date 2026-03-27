package com.projectj.projectj_java.app.inventory.infrastructure.adapter.external;

import com.projectj.projectj_java.app.inventory.domain.model.ProductStockInfo;
import com.projectj.projectj_java.app.inventory.domain.port.out.ProductStockPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Null/fallback implementation of ProductStockPort.
 * Used as a no-op when the products module is unavailable (e.g. in isolated unit tests).
 * Not @Primary — only activated when the real ProductStockAdapter is not present.
 */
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
