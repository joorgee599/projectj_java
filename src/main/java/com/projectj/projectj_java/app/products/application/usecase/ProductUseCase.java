package com.projectj.projectj_java.app.products.application.usecase;

import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.domain.model.Product;

import java.util.List;

/**
 * Product use case interface defining all CRUD operations.
 * Follows the same pattern as PermissionUseCase and RoleUseCase.
 */
public interface ProductUseCase {
    
    Product create(Product product);
    
    Product update(Long id, Product product);
    
    void delete(Long id);
    
    Product getById(Long id);
    
    List<Product> getAll();
    
    /**
     * Lists all products with enriched data (category and brand names).
     * @return list of enriched product responses
     */
    List<ProductResponse> getAllEnriched();
    
    /**
     * Updates only the status of a product.
     * @param id the product id
     * @param status the new status value
     * @return updated product
     */
    Product updateStatus(Long id, Integer status);

    /**
     * Updates only the stock of a product.
     * Called by the inventory module via ProductStockAdapter.
     * @param id the product id
     * @param newStock the new absolute stock value
     */
    void updateStock(Long id, int newStock);
}
