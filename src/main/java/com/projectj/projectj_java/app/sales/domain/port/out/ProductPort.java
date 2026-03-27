package com.projectj.projectj_java.app.sales.domain.port.out;

import com.projectj.projectj_java.app.sales.domain.model.ProductSaleInfo;

import java.util.Optional;

public interface ProductPort {
    Optional<ProductSaleInfo> findById(Long productId);
    void updateStock(Long productId, int newStock);
}
