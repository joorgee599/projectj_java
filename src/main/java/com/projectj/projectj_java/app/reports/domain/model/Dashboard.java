package com.projectj.projectj_java.app.reports.domain.model;

import java.util.List;

public record Dashboard(
        SalesSummary salesSummary,
        InventoryValue inventoryValue,
        List<TopProduct> topProducts,
        List<TopClient> topClients
) {}
