package com.projectj.projectj_java.app.reports.application.usecase;

import com.projectj.projectj_java.app.reports.domain.model.*;

import java.time.LocalDate;
import java.util.List;

public interface ReportUseCase {
    Dashboard getDashboard(LocalDate from, LocalDate to);
    SalesSummary getSalesSummary(LocalDate from, LocalDate to);
    List<TopProduct> getTopProducts(int limit, LocalDate from, LocalDate to);
    List<TopClient> getTopClients(int limit, LocalDate from, LocalDate to);
    List<SalesByCategory> getSalesByCategory(LocalDate from, LocalDate to);
    List<SalesByBrand> getSalesByBrand(LocalDate from, LocalDate to);
    InventoryValue getInventoryValue();
    List<RevenueTimePoint> getRevenueOverTime(String period, LocalDate from, LocalDate to);
}
