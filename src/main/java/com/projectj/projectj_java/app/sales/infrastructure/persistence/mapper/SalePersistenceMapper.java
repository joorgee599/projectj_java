package com.projectj.projectj_java.app.sales.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.entity.SaleDetailEntity;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.entity.SaleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SalePersistenceMapper {

    @Mapping(target = "details", ignore = true)
    Sale toDomain(SaleEntity entity);

    @Mapping(target = "details", ignore = true)
    SaleEntity toEntity(Sale domain);

    List<Sale> toDomainList(List<SaleEntity> entities);

    SaleDetail toDomain(SaleDetailEntity entity);

    @Mapping(target = "sale", ignore = true)
    SaleDetailEntity toEntity(SaleDetail domain);

    List<SaleDetail> toDomainDetailList(List<SaleDetailEntity> entities);
}
