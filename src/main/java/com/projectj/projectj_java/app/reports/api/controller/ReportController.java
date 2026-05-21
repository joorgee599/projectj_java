package com.projectj.projectj_java.app.reports.api.controller;

import com.projectj.projectj_java.app.reports.api.dto.response.*;
import com.projectj.projectj_java.app.reports.api.mapper.ReportApiMapper;
import com.projectj.projectj_java.app.reports.application.usecase.ReportUseCase;
import com.projectj.projectj_java.app.reports.domain.model.*;
import com.projectj.projectj_java.shared.response.ApiReturn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Dashboard and reporting endpoints")
public class ReportController {

    private final ReportUseCase reportUseCase;
    private final ReportApiMapper reportApiMapper;

    @GetMapping("/dashboard")
    @Operation(summary = "Get complete dashboard with all KPIs in a single call")
    public ResponseEntity<ApiReturn<DashboardResponse>> getDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        Dashboard dashboard = reportUseCase.getDashboard(effectiveFrom, effectiveTo);
        DashboardResponse response = reportApiMapper.toResponse(dashboard);
        return ResponseEntity.ok(ApiReturn.ok("Dashboard retrieved successfully", response));
    }

    @GetMapping("/sales-summary")
    @Operation(summary = "Get sales KPIs: total revenue, average ticket, counts by status")
    public ResponseEntity<ApiReturn<SalesSummaryResponse>> getSalesSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        SalesSummary summary = reportUseCase.getSalesSummary(effectiveFrom, effectiveTo);
        SalesSummaryResponse response = reportApiMapper.toResponse(summary);
        return ResponseEntity.ok(ApiReturn.ok("Sales summary retrieved successfully", response));
    }

    @GetMapping("/top-products")
    @Operation(summary = "Get top selling products by revenue")
    public ResponseEntity<ApiReturn<List<TopProductResponse>>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        List<TopProduct> products = reportUseCase.getTopProducts(limit, effectiveFrom, effectiveTo);
        List<TopProductResponse> response = reportApiMapper.toTopProductResponseList(products);
        return ResponseEntity.ok(ApiReturn.ok("Top products retrieved successfully", response));
    }

    @GetMapping("/top-clients")
    @Operation(summary = "Get top clients by total spend")
    public ResponseEntity<ApiReturn<List<TopClientResponse>>> getTopClients(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        List<TopClient> clients = reportUseCase.getTopClients(limit, effectiveFrom, effectiveTo);
        List<TopClientResponse> response = reportApiMapper.toTopClientResponseList(clients);
        return ResponseEntity.ok(ApiReturn.ok("Top clients retrieved successfully", response));
    }

    @GetMapping("/sales-by-category")
    @Operation(summary = "Get sales grouped by product category")
    public ResponseEntity<ApiReturn<List<SalesByCategoryResponse>>> getSalesByCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        List<SalesByCategory> categories = reportUseCase.getSalesByCategory(effectiveFrom, effectiveTo);
        List<SalesByCategoryResponse> response = reportApiMapper.toSalesByCategoryResponseList(categories);
        return ResponseEntity.ok(ApiReturn.ok("Sales by category retrieved successfully", response));
    }

    @GetMapping("/sales-by-brand")
    @Operation(summary = "Get sales grouped by product brand")
    public ResponseEntity<ApiReturn<List<SalesByBrandResponse>>> getSalesByBrand(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        List<SalesByBrand> brands = reportUseCase.getSalesByBrand(effectiveFrom, effectiveTo);
        List<SalesByBrandResponse> response = reportApiMapper.toSalesByBrandResponseList(brands);
        return ResponseEntity.ok(ApiReturn.ok("Sales by brand retrieved successfully", response));
    }

    @GetMapping("/inventory-value")
    @Operation(summary = "Get inventory value summary and stock alerts")
    public ResponseEntity<ApiReturn<InventoryValueResponse>> getInventoryValue() {
        InventoryValue value = reportUseCase.getInventoryValue();
        InventoryValueResponse response = reportApiMapper.toResponse(value);
        return ResponseEntity.ok(ApiReturn.ok("Inventory value retrieved successfully", response));
    }

    @GetMapping("/revenue-over-time")
    @Operation(summary = "Get revenue time series for charts (DAILY, WEEKLY, MONTHLY)")
    public ResponseEntity<ApiReturn<List<RevenueTimePointResponse>>> getRevenueOverTime(
            @RequestParam(defaultValue = "MONTHLY") String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().withDayOfYear(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        List<RevenueTimePoint> points = reportUseCase.getRevenueOverTime(period, effectiveFrom, effectiveTo);
        List<RevenueTimePointResponse> response = reportApiMapper.toRevenueTimePointResponseList(points);
        return ResponseEntity.ok(ApiReturn.ok("Revenue over time retrieved successfully", response));
    }
}
