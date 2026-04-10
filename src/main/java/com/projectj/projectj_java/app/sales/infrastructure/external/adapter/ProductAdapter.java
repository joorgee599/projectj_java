package com.projectj.projectj_java.app.sales.infrastructure.external.adapter;

import com.projectj.projectj_java.app.products.domain.port.out.ProductRepositoryPort;
import com.projectj.projectj_java.app.sales.domain.model.ProductSaleInfo;
import com.projectj.projectj_java.app.sales.domain.port.out.ProductPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Calls ProductRepositoryPort (products module domain port) to get product data for sales.
 */
@Profile("monolith")
@Component
@RequiredArgsConstructor
public class ProductAdapter implements ProductPort {

    private final ProductRepositoryPort productRepositoryPort;

    @Override
    public Optional<ProductSaleInfo> findById(Long productId) {
        return productRepositoryPort.findById(productId)
                .map(product -> new ProductSaleInfo(product.getId(), product.getName(), product.getPrice(), product.getStock()));
    }

    @Override
    public void updateStock(Long productId, int newStock) {
        productRepositoryPort.findById(productId).ifPresent(product -> {
            product.setStock(newStock);
            productRepositoryPort.save(product);
        });
    }
}
