package com.projectj.projectj_java.app.inventory.infrastructure.external.adapter;

import com.projectj.projectj_java.app.inventory.domain.model.ProductStockInfo;
import com.projectj.projectj_java.app.inventory.domain.port.out.ProductStockPort;
import com.projectj.projectj_java.app.inventory.infrastructure.external.dto.ProductDto;
import com.projectj.projectj_java.app.products.domain.port.out.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Real implementation of ProductStockPort.
 * Calls ProductRepositoryPort (products module domain port) to get product data for inventory.
 */
@Profile("monolith")
@Component
@RequiredArgsConstructor
public class ProductStockAdapter implements ProductStockPort {

    private final ProductRepositoryPort productRepositoryPort;

    @Override
    public Optional<ProductStockInfo> findById(Long productId) {
        return productRepositoryPort.findById(productId)
                .map(product -> new ProductDto(product.getId(), product.getName(), product.getStock(), product.getMinStock(), product.getMaxStock()))
                .map(dto -> new ProductStockInfo(dto.getId(), dto.getName(), dto.getStock(), dto.getMinStock(), dto.getMaxStock()));
    }

    @Override
    public void updateStock(Long productId, int newStock) {
        productRepositoryPort.findById(productId).ifPresent(product -> {
            product.setStock(newStock);
            productRepositoryPort.save(product);
        });
    }
}
