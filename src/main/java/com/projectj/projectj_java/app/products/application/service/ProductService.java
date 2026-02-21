package com.projectj.projectj_java.app.products.application.service;

import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.application.usecase.ListProductsUseCase;
import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import com.projectj.projectj_java.app.products.domain.port.out.ProductRepositoryPort;
import com.projectj.projectj_java.app.products.domain.exception.ProductException;
import com.projectj.projectj_java.app.products.domain.exception.ProductExceptionMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService implements ListProductsUseCase {

    private final ProductRepositoryPort repositoryPort;
    private final CategoryPort categoryPort;
    private final BrandPort brandPort;

    @Override
    public List<Product> execute() {
        try {
            return repositoryPort.findAll();
        } catch (Exception e) {
            throw new ProductException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ProductExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    // New method for enriched data
    public List<ProductResponse> executeEnriched() {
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
                    .createdAt(p.getCreatedAt())
                    .updatedAt(p.getUpdatedAt())
                    .build()).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ProductException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ProductExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }
}
