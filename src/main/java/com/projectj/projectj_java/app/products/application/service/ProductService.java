package com.projectj.projectj_java.app.products.application.service;

import com.projectj.projectj_java.app.products.application.usecase.ProductUseCase;
import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import com.projectj.projectj_java.app.products.domain.port.out.ImageStoragePort;
import com.projectj.projectj_java.app.products.domain.port.out.ProductRepositoryPort;
import com.projectj.projectj_java.app.products.domain.exception.ProductException;
import com.projectj.projectj_java.app.products.domain.exception.ProductExceptionMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {

    private final ProductRepositoryPort repositoryPort;
    private final CategoryPort categoryPort;
    private final BrandPort brandPort;
    private final ImageStoragePort imageStoragePort;

    @Override
    @Transactional
    public Product create(Product product) {
        if (repositoryPort.existsByCode(product.getCode())) {
            throw new ProductException(
                    HttpStatus.BAD_REQUEST,
                    ProductExceptionMessages.PRODUCT_ALREADY_EXISTS.getMessage());
        }
        product.setStatus(1);
        product.setStock(0);
        return repositoryPort.save(product);
    }

    @Override
    @Transactional
    public Product update(Long id, Product product) {
        Product existingProduct = repositoryPort.findById(id)
                .orElseThrow(() -> new ProductException(
                        HttpStatus.NOT_FOUND,
                        ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage()));

        validateCodeUniqueness(id, product, existingProduct);
        applyFieldUpdates(existingProduct, product);
        if (product.getImage() != null) existingProduct.setImage(product.getImage());
        existingProduct.setId(id);
        return repositoryPort.save(existingProduct);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product existing = repositoryPort.findById(id)
                .orElseThrow(() -> new ProductException(
                        HttpStatus.NOT_FOUND,
                        ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage()));
        repositoryPort.deleteById(id);
        imageStoragePort.deleteByUrl(existing.getImage());
    }

    @Override
    @Transactional(readOnly = true)
    public Product getById(Long id) {
        Product product = repositoryPort.findById(id)
                .orElseThrow(() -> new ProductException(
                        HttpStatus.NOT_FOUND,
                        ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage()));
        product.setCategoryName(categoryPort.getNamesById(Set.of(product.getCategoryId())).getOrDefault(product.getCategoryId(), "Unknown"));
        product.setBrandName(brandPort.getNamesById(Set.of(product.getBrandId())).getOrDefault(product.getBrandId(), "Unknown"));
        return product;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> getAll(Pageable pageable) {
        Page<Product> products = repositoryPort.findAll(pageable);

        Set<Long> categoryIds = products.getContent().stream()
                .map(Product::getCategoryId)
                .collect(java.util.stream.Collectors.toSet());
        Set<Long> brandIds = products.getContent().stream()
                .map(Product::getBrandId)
                .collect(java.util.stream.Collectors.toSet());

        Map<Long, String> categoryNames = categoryPort.getNamesById(categoryIds);
        Map<Long, String> brandNames = brandPort.getNamesById(brandIds);

        return products.map(p -> {
            p.setCategoryName(categoryNames.getOrDefault(p.getCategoryId(), "Unknown"));
            p.setBrandName(brandNames.getOrDefault(p.getBrandId(), "Unknown"));
            return p;
        });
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

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllUnpaged() {
        List<Product> products = repositoryPort.findAllActive();
        if (products.isEmpty()) return products;

        Set<Long> categoryIds = products.stream().map(Product::getCategoryId).collect(java.util.stream.Collectors.toSet());
        Set<Long> brandIds    = products.stream().map(Product::getBrandId).collect(java.util.stream.Collectors.toSet());
        Map<Long, String> categoryNames = categoryPort.getNamesById(categoryIds);
        Map<Long, String> brandNames    = brandPort.getNamesById(brandIds);

        products.forEach(p -> {
            p.setCategoryName(categoryNames.getOrDefault(p.getCategoryId(), "Unknown"));
            p.setBrandName(brandNames.getOrDefault(p.getBrandId(), "Unknown"));
        });
        return products;
    }

    @Override
    @Transactional
    public Product createWithImage(Product product, InputStream imageStream, String originalFilename, String contentType) {
        if (repositoryPort.existsByCode(product.getCode())) {
            throw new ProductException(
                    HttpStatus.BAD_REQUEST,
                    ProductExceptionMessages.PRODUCT_ALREADY_EXISTS.getMessage());
        }
        String imageUrl = null;
        try {
            imageUrl = imageStoragePort.store(imageStream, originalFilename, contentType);
            product.setImage(imageUrl);
            product.setStatus(1);
            product.setStock(0);
            return repositoryPort.save(product);
        } catch (RuntimeException e) {
            if (imageUrl != null) {
                imageStoragePort.deleteByUrl(imageUrl);
            }
            throw e;
        }
    }

    @Override
    @Transactional
    public Product updateWithImage(Long id, Product product, InputStream imageStream, String originalFilename, String contentType) {
        Product existing = repositoryPort.findById(id)
                .orElseThrow(() -> new ProductException(
                        HttpStatus.NOT_FOUND,
                        ProductExceptionMessages.PRODUCT_NOT_FOUND.getMessage()));

        validateCodeUniqueness(id, product, existing);
        String oldImageUrl = existing.getImage();
        String newImageUrl = null;
        try {
            newImageUrl = imageStoragePort.store(imageStream, originalFilename, contentType);
            applyFieldUpdates(existing, product);
            existing.setImage(newImageUrl);
            existing.setId(id);
            Product saved = repositoryPort.save(existing);
            imageStoragePort.deleteByUrl(oldImageUrl);
            return saved;
        } catch (RuntimeException e) {
            if (newImageUrl != null) {
                imageStoragePort.deleteByUrl(newImageUrl);
            }
            throw e;
        }
    }

    private void validateCodeUniqueness(Long id, Product updates, Product existing) {
        if (updates.getCode() != null && !updates.getCode().equals(existing.getCode())) {
            if (repositoryPort.existsByCodeAndIdNot(updates.getCode(), id)) {
                throw new ProductException(
                        HttpStatus.BAD_REQUEST,
                        ProductExceptionMessages.PRODUCT_ALREADY_EXISTS.getMessage());
            }
        }
    }

    private void applyFieldUpdates(Product existing, Product updates) {
        if (updates.getName() != null) existing.setName(updates.getName());
        if (updates.getDescription() != null) existing.setDescription(updates.getDescription());
        if (updates.getCode() != null) existing.setCode(updates.getCode());
        if (updates.getPrice() != null) existing.setPrice(updates.getPrice());
        if (updates.getCategoryId() != null) existing.setCategoryId(updates.getCategoryId());
        if (updates.getBrandId() != null) existing.setBrandId(updates.getBrandId());
        if (updates.getMinStock() != null) existing.setMinStock(updates.getMinStock());
        if (updates.getMaxStock() != null) existing.setMaxStock(updates.getMaxStock());
        if (updates.getStatus() != null) existing.setStatus(updates.getStatus());
    }
}
