package com.projectj.projectj_java.app.brands.api.mapper;

import com.projectj.projectj_java.app.brands.api.dto.request.BrandRequest;
import com.projectj.projectj_java.app.brands.api.dto.request.UpdateBrandRequest;
import com.projectj.projectj_java.app.brands.api.dto.response.BrandResponse;
import com.projectj.projectj_java.app.brands.domain.model.Brand;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BrandApiMapper {
    BrandResponse toResponse(Brand domain);
    List<BrandResponse> toResponseList(List<Brand> domainList);
    Brand toDomain(BrandRequest request);
    Brand toDomain(UpdateBrandRequest request);
}
