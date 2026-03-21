package com.projectj.projectj_java.app.products.api.mapper;

import com.projectj.projectj_java.app.products.api.dto.request.ProductRequest;
import com.projectj.projectj_java.app.products.api.dto.request.UpdateProductRequest;
import com.projectj.projectj_java.app.products.api.dto.response.ProductResponse;
import com.projectj.projectj_java.app.products.domain.model.Product;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductApiMapper {

    ProductResponse toResponse(Product domain);

    List<ProductResponse> toResponseList(List<Product> domainList);

    Product toDomain(ProductRequest request);

    Product toDomain(UpdateProductRequest request);
}
