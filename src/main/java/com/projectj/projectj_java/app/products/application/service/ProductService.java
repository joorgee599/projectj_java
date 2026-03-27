package com.projectj.projectj_java.app.products.application.service;

import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.application.usecase.ProductUseCase;
import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import com.projectj.projectj_java.app.products.domain.port.out.ProductRepositoryPort;
import com.projectj.projectj_java.app.products.domain.exception.ProductException;
import com.projectj.projectj_java.app.products.domain.exception.ProductExceptionMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {

    private final ProductRepositoryPort repositoryPort;
    private final CategoryPort categoryPort;
    private final BrandPort brandPort;

    @Override
    @Transactional
    public Product create(Product product) {
        // Validate unique code
        if (repositoryPort.existsByCode(product.getCode())) {
            throw new ProductException(
                    HttpStatus.BAD_REQUEST,
                    "Product code already exists");
        }
        
        // Set default values
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        
        return repositoryPort.save(product);
    }

    @Override
    @Transactional
    public Product update(Long id, Product product) {
        // Verify product exists
        Product existingProduct = repositoryPort.findById(id)
                .orElseThrow(() -> new ProductException(
                        HttpStatus.NOT_FOUND,
                        ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage()));
        
        // Validate unique code if changed
        if (product.getCode() != null && !product.getCode().equals(existingProduct.getCode())) {
            if (repositoryPort.existsByCodeAndIdNot(product.getCode(), id)) {
                throw new ProductException(
                        HttpStatus.BAD_REQUEST,
                        "Product code already exists");
            }
        }
        
        // Update only provided fields
        if (product.getName() != null) existingProduct.setName(product.getName());
        if (product.getDescription() != null) existingProduct.setDescription(product.getDescription());
        if (product.getCode() != null) existingProduct.setCode(product.getCode());
        if (product.getPrice() != null) existingProduct.setPrice(product.getPrice());
        if (product.getImage() != null) existingProduct.setImage(product.getImage());
        if (product.getCategoryId() != null) existingProduct.setCategoryId(product.getCategoryId());
        if (product.getBrandId() != null) existingProduct.setBrandId(product.getBrandId());
        if (product.getStock() != null) existingProduct.setStock(product.getStock());
        if (product.getMinStock() != null) existingProduct.setMinStock(product.getMinStock());
        if (product.getMaxStock() != null) existingProduct.setMaxStock(product.getMaxStock());
        if (product.getStatus() != null) existingProduct.setStatus(product.getStatus());
        
        existingProduct.setId(id);
        return repositoryPort.save(existingProduct);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repositoryPort.findById(id).isPresent()) {
            throw new ProductException(
                    HttpStatus.NOT_FOUND,
                    ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage());
        }
        repositoryPort.deleteById(id);
    }

    @Override
    public Product getById(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new ProductException(
                        HttpStatus.NOT_FOUND,
                        ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage()));
    }

    @Override
    public List<Product> getAll() {
        try {
            return repositoryPort.findAll();
        } catch (Exception e) {
            throw new ProductException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ProductExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public List<ProductResponse> getAllEnriched() {
        try {
            List<Product> products = repositoryPort.findAll();

            Set<Long> categoryIds = products.stream()
                    .map(Product::getCategoryId)
                    .collect(Collectors.toSet());

            Set<Long> brandIds = products.stream()
                    .map(Product::getBrandId)
                    .collect(Collectors.toSet());

            Map<Long, String> categoryNames = categoryPort.obtenerNombresPorIds(categoryIds);
            Map<Long, String> brandNames = brandPort.obtenerNombresPorIds(brandIds);

            return products.stream().map(p -> ProductResponse.builder()
                    .id(p.getId())
                    .name(p.getName())
                    .description(p.getDescription())
                    .code(p.getCode())
                    .price(p.getPrice())
                    .image(p.getImage())
                    .categoryId(p.getCategoryId())
                    .categoryName(categoryNames.getOrDefault(p.getCategoryId(), "Unknown"))
                    .brandId(p.getBrandId())
                    .brandName(brandNames.getOrDefault(p.getBrandId(), "Unknown"))
                    .status(p.getStatus())
                    .stock(p.getStock())
                    .minStock(p.getMinStock())
                    .maxStock(p.getMaxStock())
                    .createdAt(p.getCreatedAt())
                    .updatedAt(p.getUpdatedAt())
                    .build()).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ProductException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ProductExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    @Transactional
    public void updateStock(Long id, int newStock) {
        Product existingProduct = repositoryPort.findById(id)
                .orElseThrow(() -> new ProductException(
                        HttpStatus.NOT_FOUND,
                        ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage()));
        existingProduct.setStock(newStock);
        repositoryPort.save(existingProduct);
    }

    @Override
    @Transactional
    public Product updateStatus(Long id, Integer status) {
        Product existingProduct = repositoryPort.findById(id)
                .orElseThrow(() -> new ProductException(
                        HttpStatus.NOT_FOUND,
                        ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage()));
        
        existingProduct.setStatus(status);
        return repositoryPort.save(existingProduct);
    }
}
