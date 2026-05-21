package com.projectj.projectj_java.app.reports.application.service;

import com.projectj.projectj_java.app.reports.domain.model.*;
import com.projectj.projectj_java.app.reports.application.usecase.ReportUseCase;
import com.projectj.projectj_java.app.reports.domain.port.out.ReportQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService implements ReportUseCase {

    private final ReportQueryPort reportQueryPort;

    @Override
    public Dashboard getDashboard(LocalDate from, LocalDate to) {
        SalesSummary salesSummary = reportQueryPort.getSalesSummary(from, to);
        InventoryValue inventoryValue = reportQueryPort.getInventoryValue();
        List<TopProduct> topProducts = reportQueryPort.getTopProducts(5, from, to);
        List<TopClient> topClients = reportQueryPort.getTopClients(5, from, to);

        return new Dashboard(salesSummary, inventoryValue, topProducts, topClients);
    }

    @Override
    public SalesSummary getSalesSummary(LocalDate from, LocalDate to) {
        return reportQueryPort.getSalesSummary(from, to);
    }

    @Override
    public List<TopProduct> getTopProducts(int limit, LocalDate from, LocalDate to) {
        return reportQueryPort.getTopProducts(limit, from, to);
    }

    @Override
    public List<TopClient> getTopClients(int limit, LocalDate from, LocalDate to) {
        return reportQueryPort.getTopClients(limit, from, to);
    }

    @Override
    public List<SalesByCategory> getSalesByCategory(LocalDate from, LocalDate to) {
        return reportQueryPort.getSalesByCategory(from, to);
    }

    @Override
    public List<SalesByBrand> getSalesByBrand(LocalDate from, LocalDate to) {
        return reportQueryPort.getSalesByBrand(from, to);
    }

    @Override
    public InventoryValue getInventoryValue() {
        return reportQueryPort.getInventoryValue();
    }

    @Override
    public List<RevenueTimePoint> getRevenueOverTime(String period, LocalDate from, LocalDate to) {
        return reportQueryPort.getRevenueOverTime(period, from, to);
    }
}
