package com.projectj.projectj_java.app.reports.api.controller;

import com.projectj.projectj_java.app.reports.api.dto.response.*;
import com.projectj.projectj_java.app.reports.api.mapper.ReportApiMapper;
import com.projectj.projectj_java.app.reports.application.usecase.ReportUseCase;
import com.projectj.projectj_java.app.reports.domain.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportUseCase reportUseCase;

    @MockBean
    private ReportApiMapper reportApiMapper;

    @MockBean
    private com.projectj.projectj_java.app.auth.infrastructure.security.JwtUtils jwtUtils;

    @MockBean
    private com.projectj.projectj_java.app.auth.application.service.TokenBlacklistService tokenBlacklistService;

    @Test
    @DisplayName("Should return 200 and full dashboard")
    @WithMockUser
    void getDashboard_returnsOk() throws Exception {
        Dashboard dashboard = new Dashboard(
                new SalesSummary(10L, BigDecimal.valueOf(5000), BigDecimal.valueOf(500), 2L, 10L, 1L),
                new InventoryValue(50L, 1000L, BigDecimal.valueOf(75000), 5L, 2L),
                List.of(new TopProduct(1L, "Producto A", 50L, BigDecimal.valueOf(2500))),
                List.of(new TopClient(1L, "Juan", "juan@test.com", 5L, BigDecimal.valueOf(3000)))
        );
        DashboardResponse response = new DashboardResponse(
                new SalesSummaryResponse(10L, BigDecimal.valueOf(5000), BigDecimal.valueOf(500), 2L, 10L, 1L),
                new InventoryValueResponse(50L, 1000L, BigDecimal.valueOf(75000), 5L, 2L),
                List.of(new TopProductResponse(1L, "Producto A", 50L, BigDecimal.valueOf(2500))),
                List.of(new TopClientResponse(1L, "Juan", "juan@test.com", 5L, BigDecimal.valueOf(3000)))
        );
        when(reportUseCase.getDashboard(any(LocalDate.class), any(LocalDate.class))).thenReturn(dashboard);
        when(reportApiMapper.toResponse(dashboard)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.salesSummary.totalSales").value(10))
                .andExpect(jsonPath("$.data.inventoryValue.totalProducts").value(50))
                .andExpect(jsonPath("$.data.topProducts[0].productName").value("Producto A"))
                .andExpect(jsonPath("$.data.topClients[0].clientName").value("Juan"));
    }

    @Test
    @DisplayName("Should return 200 and sales summary with date filters")
    @WithMockUser
    void getSalesSummary_returnsOk() throws Exception {
        SalesSummary summary = new SalesSummary(
                10L, BigDecimal.valueOf(5000), BigDecimal.valueOf(500), 2L, 10L, 1L
        );
        SalesSummaryResponse response = new SalesSummaryResponse(
                10L, BigDecimal.valueOf(5000), BigDecimal.valueOf(500), 2L, 10L, 1L
        );
        when(reportUseCase.getSalesSummary(any(LocalDate.class), any(LocalDate.class))).thenReturn(summary);
        when(reportApiMapper.toResponse(summary)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/sales-summary")
                        .param("from", "2026-01-01")
                        .param("to", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalSales").value(10))
                .andExpect(jsonPath("$.data.totalRevenue").value(5000));
    }

    @Test
    @DisplayName("Should return 200 and top products")
    @WithMockUser
    void getTopProducts_returnsOk() throws Exception {
        List<TopProduct> products = List.of(
                new TopProduct(1L, "Producto A", 50L, BigDecimal.valueOf(2500))
        );
        List<TopProductResponse> response = List.of(
                new TopProductResponse(1L, "Producto A", 50L, BigDecimal.valueOf(2500))
        );
        when(reportUseCase.getTopProducts(anyInt(), any(LocalDate.class), any(LocalDate.class))).thenReturn(products);
        when(reportApiMapper.toTopProductResponseList(products)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/top-products").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].productName").value("Producto A"))
                .andExpect(jsonPath("$.data[0].totalQuantity").value(50));
    }

    @Test
    @DisplayName("Should return 200 and top clients")
    @WithMockUser
    void getTopClients_returnsOk() throws Exception {
        List<TopClient> clients = List.of(
                new TopClient(1L, "Juan", "juan@test.com", 5L, BigDecimal.valueOf(3000))
        );
        List<TopClientResponse> response = List.of(
                new TopClientResponse(1L, "Juan", "juan@test.com", 5L, BigDecimal.valueOf(3000))
        );
        when(reportUseCase.getTopClients(anyInt(), any(LocalDate.class), any(LocalDate.class))).thenReturn(clients);
        when(reportApiMapper.toTopClientResponseList(clients)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/top-clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].clientName").value("Juan"));
    }

    @Test
    @DisplayName("Should return 200 and sales by category")
    @WithMockUser
    void getSalesByCategory_returnsOk() throws Exception {
        List<SalesByCategory> categories = List.of(
                new SalesByCategory(1L, "Electrónicos", 30L, BigDecimal.valueOf(4500))
        );
        List<SalesByCategoryResponse> response = List.of(
                new SalesByCategoryResponse(1L, "Electrónicos", 30L, BigDecimal.valueOf(4500))
        );
        when(reportUseCase.getSalesByCategory(any(LocalDate.class), any(LocalDate.class))).thenReturn(categories);
        when(reportApiMapper.toSalesByCategoryResponseList(categories)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/sales-by-category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].categoryName").value("Electrónicos"));
    }

    @Test
    @DisplayName("Should return 200 and sales by brand")
    @WithMockUser
    void getSalesByBrand_returnsOk() throws Exception {
        List<SalesByBrand> brands = List.of(
                new SalesByBrand(1L, "Samsung", 20L, BigDecimal.valueOf(6000))
        );
        List<SalesByBrandResponse> response = List.of(
                new SalesByBrandResponse(1L, "Samsung", 20L, BigDecimal.valueOf(6000))
        );
        when(reportUseCase.getSalesByBrand(any(LocalDate.class), any(LocalDate.class))).thenReturn(brands);
        when(reportApiMapper.toSalesByBrandResponseList(brands)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/sales-by-brand"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].brandName").value("Samsung"));
    }

    @Test
    @DisplayName("Should return 200 and inventory value")
    @WithMockUser
    void getInventoryValue_returnsOk() throws Exception {
        InventoryValue inventory = new InventoryValue(
                50L, 1000L, BigDecimal.valueOf(75000), 5L, 2L
        );
        InventoryValueResponse response = new InventoryValueResponse(
                50L, 1000L, BigDecimal.valueOf(75000), 5L, 2L
        );
        when(reportUseCase.getInventoryValue()).thenReturn(inventory);
        when(reportApiMapper.toResponse(inventory)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/inventory-value"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalProducts").value(50))
                .andExpect(jsonPath("$.data.lowStockCount").value(5));
    }

    @Test
    @DisplayName("Should return 200 and revenue time series")
    @WithMockUser
    void getRevenueOverTime_returnsOk() throws Exception {
        List<RevenueTimePoint> points = List.of(
                new RevenueTimePoint("2026-01", BigDecimal.valueOf(1000), 5L),
                new RevenueTimePoint("2026-02", BigDecimal.valueOf(2000), 8L)
        );
        List<RevenueTimePointResponse> response = List.of(
                new RevenueTimePointResponse("2026-01", BigDecimal.valueOf(1000), 5L),
                new RevenueTimePointResponse("2026-02", BigDecimal.valueOf(2000), 8L)
        );
        when(reportUseCase.getRevenueOverTime(anyString(), any(LocalDate.class), any(LocalDate.class))).thenReturn(points);
        when(reportApiMapper.toRevenueTimePointResponseList(points)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/revenue-over-time").param("period", "MONTHLY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].period").value("2026-01"))
                .andExpect(jsonPath("$.data[1].salesCount").value(8));
    }
}
