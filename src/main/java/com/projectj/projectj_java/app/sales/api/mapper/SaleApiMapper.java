package com.projectj.projectj_java.app.sales.api.mapper;

import com.projectj.projectj_java.app.sales.api.dto.request.CreateSaleRequest;
import com.projectj.projectj_java.app.sales.api.dto.request.SaleDetailRequest;
import com.projectj.projectj_java.app.sales.api.dto.request.UpdateSaleRequest;
import com.projectj.projectj_java.app.sales.api.dto.response.SaleDetailResponse;
import com.projectj.projectj_java.app.sales.api.dto.response.SaleResponse;
import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SaleApiMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Sale toDomain(CreateSaleRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Sale toDomain(UpdateSaleRequest request);

    SaleResponse toResponse(Sale domain);

    List<SaleResponse> toResponseList(List<Sale> domains);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "saleId", ignore = true)
    @Mapping(target = "unitPrice", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    SaleDetail toDomain(SaleDetailRequest request);

    SaleDetailResponse toDetailResponse(SaleDetail domain);
}
