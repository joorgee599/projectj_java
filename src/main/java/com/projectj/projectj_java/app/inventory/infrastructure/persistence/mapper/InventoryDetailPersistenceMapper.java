package com.projectj.projectj_java.app.inventory.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryDetailEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryDetailPersistenceMapper {

    InventoryDetail toDomain(InventoryDetailEntity entity);

    @Mapping(target = "inventory", ignore = true)
    InventoryDetailEntity toEntity(InventoryDetail domain);

    List<InventoryDetail> toDomainList(List<InventoryDetailEntity> entities);
}
