package com.projectj.projectj_java.app.reports.api.dto.response;

import java.util.List;

public record DashboardResponse(
        SalesSummaryResponse salesSummary,
        InventoryValueResponse inventoryValue,
        List<TopProductResponse> topProducts,
        List<TopClientResponse> topClients
) {}
