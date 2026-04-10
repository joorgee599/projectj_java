package com.projectj.projectj_java.app.products.application.usecase;

import com.projectj.projectj_java.app.products.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.InputStream;
import java.util.List;

public interface ProductUseCase {

    Product create(Product product);

    Product update(Long id, Product product);

    void delete(Long id);

    Product getById(Long id);

    /**
     * Lists all products paginated, enriched with category and brand names.
     */
    Page<Product> getAll(Pageable pageable);

    /**
     * Updates only the status of a product.
     */
    Product updateStatus(Long id, Integer status);

    /**
     * Updates only the stock of a product.
     * Called by the inventory module via ProductStockAdapter.
     */
    void updateStock(Long id, int newStock);

    List<Product> getAllUnpaged();

    Product createWithImage(Product product, InputStream imageStream, String originalFilename, String contentType);

    Product updateWithImage(Long id, Product product, InputStream imageStream, String originalFilename, String contentType);
}
