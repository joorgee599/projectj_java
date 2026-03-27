package com.projectj.projectj_java.app.inventory.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryPersistenceMapper {

    @Mapping(target = "details", ignore = true)
    Inventory toDomain(InventoryEntity entity);

    @Mapping(target = "details", ignore = true)
    InventoryEntity toEntity(Inventory domain);

    List<Inventory> toDomainList(List<InventoryEntity> entities);
}
