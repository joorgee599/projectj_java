package com.projectj.projectj_java.app.products.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.products.domain.model.Product;
import com.projectj.projectj_java.app.products.infrastructure.persistence.entity.ProductJpaEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductPersistenceMapper {

    Product toDomain(ProductJpaEntity entity);

    ProductJpaEntity toEntity(Product domain);
}
