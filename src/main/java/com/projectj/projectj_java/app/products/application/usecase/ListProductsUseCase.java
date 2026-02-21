package com.projectj.projectj_java.app.products.application.usecase;

import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.domain.model.Product;
import java.util.List;

public interface ListProductsUseCase {
    List<Product> execute();

    List<ProductResponse> executeEnriched();
}
