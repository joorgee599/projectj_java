package com.projectj.projectj_java.app.reports.api.mapper;

import com.projectj.projectj_java.app.reports.api.dto.response.*;
import com.projectj.projectj_java.app.reports.domain.model.*;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReportApiMapper {

    SalesSummaryResponse toResponse(SalesSummary domain);

    TopProductResponse toResponse(TopProduct domain);
    List<TopProductResponse> toTopProductResponseList(List<TopProduct> domainList);

    TopClientResponse toResponse(TopClient domain);
    List<TopClientResponse> toTopClientResponseList(List<TopClient> domainList);

    SalesByCategoryResponse toResponse(SalesByCategory domain);
    List<SalesByCategoryResponse> toSalesByCategoryResponseList(List<SalesByCategory> domainList);

    SalesByBrandResponse toResponse(SalesByBrand domain);
    List<SalesByBrandResponse> toSalesByBrandResponseList(List<SalesByBrand> domainList);

    InventoryValueResponse toResponse(InventoryValue domain);

    RevenueTimePointResponse toResponse(RevenueTimePoint domain);
    List<RevenueTimePointResponse> toRevenueTimePointResponseList(List<RevenueTimePoint> domainList);

    DashboardResponse toResponse(Dashboard domain);
}
