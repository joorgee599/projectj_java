package com.projectj.projectj_java.app.brands.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.brands.domain.model.Brand;
import com.projectj.projectj_java.app.brands.infrastructure.persistence.entity.BrandJpaEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BrandPersistenceMapper {

    Brand toDomain(BrandJpaEntity entity);

    BrandJpaEntity toEntity(Brand domain);
}
