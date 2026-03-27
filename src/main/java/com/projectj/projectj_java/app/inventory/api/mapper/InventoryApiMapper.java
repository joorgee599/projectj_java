package com.projectj.projectj_java.app.inventory.api.mapper;

import com.projectj.projectj_java.app.inventory.api.dto.request.CreateInventoryRequest;
import com.projectj.projectj_java.app.inventory.api.dto.request.InventoryDetailRequest;
import com.projectj.projectj_java.app.inventory.api.dto.request.UpdateInventoryRequest;
import com.projectj.projectj_java.app.inventory.api.dto.response.InventoryDetailResponse;
import com.projectj.projectj_java.app.inventory.api.dto.response.InventoryResponse;
import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryApiMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Inventory toDomain(CreateInventoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Inventory toDomain(UpdateInventoryRequest request);

    InventoryResponse toResponse(Inventory domain);

    List<InventoryResponse> toResponseList(List<Inventory> domains);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "inventoryId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    InventoryDetail toDomain(InventoryDetailRequest request);

    InventoryDetailResponse toResponse(InventoryDetail domain);
}
