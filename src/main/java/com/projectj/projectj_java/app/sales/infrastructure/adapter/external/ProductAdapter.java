package com.projectj.projectj_java.app.sales.infrastructure.adapter.external;

import com.projectj.projectj_java.app.products.application.usecase.ProductUseCase;
import com.projectj.projectj_java.app.sales.domain.model.ProductSaleInfo;
import com.projectj.projectj_java.app.sales.domain.port.out.ProductPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Calls ProductUseCase (products module application port) to get product data for sales.
 * Does NOT import any products infrastructure class — only the use case interface.
 */
@Component
@RequiredArgsConstructor
public class ProductAdapter implements ProductPort {

    private final ProductUseCase productUseCase;

    @Override
    public Optional<ProductSaleInfo> findById(Long productId) {
        try {
            var product = productUseCase.getById(productId);
            return Optional.of(new ProductSaleInfo(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    product.getStock()
            ));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void updateStock(Long productId, int newStock) {
        productUseCase.updateStock(productId, newStock);
    }
}
