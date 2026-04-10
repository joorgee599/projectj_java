package com.projectj.projectj_java.app.sales.infrastructure.external.adapter;

import com.projectj.projectj_java.app.sales.domain.model.ProductSaleInfo;
import com.projectj.projectj_java.app.sales.domain.port.out.ProductPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Null/fallback implementation of ProductPort.
 * Used when the products module is unavailable (e.g. testing, standalone mode).
 */
@Profile("!microservice & !monolith")
@Component
public class ProductNullAdapter implements ProductPort {

    @Override
    public Optional<ProductSaleInfo> findById(Long productId) {
        return Optional.empty();
    }

    @Override
    public void updateStock(Long productId, int newStock) {
        // no-op fallback
    }
}
