package com.projectj.projectj_java.app.inventory.infrastructure.adapter.external;

import com.projectj.projectj_java.app.inventory.domain.model.ProductStockInfo;
import com.projectj.projectj_java.app.inventory.domain.port.out.ProductStockPort;
import com.projectj.projectj_java.app.products.application.usecase.ProductUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Real implementation of ProductStockPort.
 * Calls ProductUseCase (an application port / interface) from the products module.
 * Does NOT import ProductService, ProductRepositoryPort, or any products infrastructure class.
 */
@Component
@Primary
@RequiredArgsConstructor
public class ProductStockAdapter implements ProductStockPort {

    private final ProductUseCase productUseCase;

    @Override
    public Optional<ProductStockInfo> findById(Long productId) {
        try {
            var product = productUseCase.getById(productId);
            return Optional.of(new ProductStockInfo(product.getId(), product.getName(), product.getStock(), product.getMinStock(), product.getMaxStock()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void updateStock(Long productId, int newStock) {
        productUseCase.updateStock(productId, newStock);
    }
}
