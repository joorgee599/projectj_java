package com.projectj.projectj_java.app.reports.domain.port.out;

import com.projectj.projectj_java.app.reports.domain.model.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Outbound port for report queries.
 * Implemented by ReportQueryAdapter using native SQL via EntityManager.
 */
public interface ReportQueryPort {
    SalesSummary getSalesSummary(LocalDate from, LocalDate to);
    List<TopProduct> getTopProducts(int limit, LocalDate from, LocalDate to);
    List<TopClient> getTopClients(int limit, LocalDate from, LocalDate to);
    List<SalesByCategory> getSalesByCategory(LocalDate from, LocalDate to);
    List<SalesByBrand> getSalesByBrand(LocalDate from, LocalDate to);
    InventoryValue getInventoryValue();
    List<RevenueTimePoint> getRevenueOverTime(String period, LocalDate from, LocalDate to);
}
