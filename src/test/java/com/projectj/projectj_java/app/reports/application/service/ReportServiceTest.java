package com.projectj.projectj_java.app.reports.application.service;

import com.projectj.projectj_java.app.reports.domain.model.*;
import com.projectj.projectj_java.app.reports.domain.port.out.ReportQueryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportQueryPort reportQueryPort;

    @InjectMocks
    private ReportService reportService;

    private final LocalDate from = LocalDate.of(2026, 1, 1);
    private final LocalDate to = LocalDate.of(2026, 12, 31);

    @Test
    void getSalesSummary_delegatesToPort() {
        SalesSummary expected = new SalesSummary(
                10L, BigDecimal.valueOf(5000), BigDecimal.valueOf(500), 2L, 10L, 1L
        );
        when(reportQueryPort.getSalesSummary(from, to)).thenReturn(expected);

        SalesSummary result = reportService.getSalesSummary(from, to);

        assertEquals(expected, result);
        verify(reportQueryPort).getSalesSummary(from, to);
    }

    @Test
    void getTopProducts_delegatesToPort() {
        List<TopProduct> expected = List.of(
                new TopProduct(1L, "Producto A", 50L, BigDecimal.valueOf(2500))
        );
        when(reportQueryPort.getTopProducts(10, from, to)).thenReturn(expected);

        List<TopProduct> result = reportService.getTopProducts(10, from, to);

        assertEquals(1, result.size());
        assertEquals("Producto A", result.get(0).productName());
        verify(reportQueryPort).getTopProducts(10, from, to);
    }

    @Test
    void getTopClients_delegatesToPort() {
        List<TopClient> expected = List.of(
                new TopClient(1L, "Juan", "juan@test.com", 5L, BigDecimal.valueOf(3000))
        );
        when(reportQueryPort.getTopClients(10, from, to)).thenReturn(expected);

        List<TopClient> result = reportService.getTopClients(10, from, to);

        assertEquals(1, result.size());
        assertEquals("Juan", result.get(0).clientName());
    }

    @Test
    void getSalesByCategory_delegatesToPort() {
        List<SalesByCategory> expected = List.of(
                new SalesByCategory(1L, "Electrónicos", 30L, BigDecimal.valueOf(4500))
        );
        when(reportQueryPort.getSalesByCategory(from, to)).thenReturn(expected);

        List<SalesByCategory> result = reportService.getSalesByCategory(from, to);

        assertEquals(1, result.size());
        assertEquals("Electrónicos", result.get(0).categoryName());
    }

    @Test
    void getSalesByBrand_delegatesToPort() {
        List<SalesByBrand> expected = List.of(
                new SalesByBrand(1L, "Samsung", 20L, BigDecimal.valueOf(6000))
        );
        when(reportQueryPort.getSalesByBrand(from, to)).thenReturn(expected);

        List<SalesByBrand> result = reportService.getSalesByBrand(from, to);

        assertEquals(1, result.size());
        assertEquals("Samsung", result.get(0).brandName());
    }

    @Test
    void getInventoryValue_delegatesToPort() {
        InventoryValue expected = new InventoryValue(
                50L, 1000L, BigDecimal.valueOf(75000), 5L, 2L
        );
        when(reportQueryPort.getInventoryValue()).thenReturn(expected);

        InventoryValue result = reportService.getInventoryValue();

        assertEquals(expected, result);
        assertEquals(50L, result.totalProducts());
    }

    @Test
    void getRevenueOverTime_delegatesToPort() {
        List<RevenueTimePoint> expected = List.of(
                new RevenueTimePoint("2026-01", BigDecimal.valueOf(1000), 5L),
                new RevenueTimePoint("2026-02", BigDecimal.valueOf(2000), 8L)
        );
        when(reportQueryPort.getRevenueOverTime("MONTHLY", from, to)).thenReturn(expected);

        List<RevenueTimePoint> result = reportService.getRevenueOverTime("MONTHLY", from, to);

        assertEquals(2, result.size());
        assertEquals("2026-01", result.get(0).period());
    }

    @Test
    void getDashboard_combinesAllReports() {
        SalesSummary salesSummary = new SalesSummary(
                10L, BigDecimal.valueOf(5000), BigDecimal.valueOf(500), 2L, 10L, 1L
        );
        InventoryValue inventoryValue = new InventoryValue(
                50L, 1000L, BigDecimal.valueOf(75000), 5L, 2L
        );
        List<TopProduct> topProducts = List.of(
                new TopProduct(1L, "Producto A", 50L, BigDecimal.valueOf(2500))
        );
        List<TopClient> topClients = List.of(
                new TopClient(1L, "Juan", "juan@test.com", 5L, BigDecimal.valueOf(3000))
        );

        when(reportQueryPort.getSalesSummary(from, to)).thenReturn(salesSummary);
        when(reportQueryPort.getInventoryValue()).thenReturn(inventoryValue);
        when(reportQueryPort.getTopProducts(5, from, to)).thenReturn(topProducts);
        when(reportQueryPort.getTopClients(5, from, to)).thenReturn(topClients);

        Dashboard result = reportService.getDashboard(from, to);

        assertNotNull(result);
        assertEquals(salesSummary, result.salesSummary());
        assertEquals(inventoryValue, result.inventoryValue());
        assertEquals(1, result.topProducts().size());
        assertEquals(1, result.topClients().size());

        verify(reportQueryPort).getSalesSummary(from, to);
        verify(reportQueryPort).getInventoryValue();
        verify(reportQueryPort).getTopProducts(5, from, to);
        verify(reportQueryPort).getTopClients(5, from, to);
    }
}
