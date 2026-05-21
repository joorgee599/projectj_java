package com.projectj.projectj_java.app.reports.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.reports.domain.model.*;
import com.projectj.projectj_java.app.reports.domain.port.out.ReportQueryPort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class ReportQueryAdapter implements ReportQueryPort {

    @PersistenceContext
    private EntityManager em;

    @Override
    public SalesSummary getSalesSummary(LocalDate from, LocalDate to) {
        String sql = """
                SELECT
                  COUNT(CASE WHEN s.status = 1 THEN 1 END),
                  COALESCE(SUM(CASE WHEN s.status = 1 THEN s.total_amount END), 0),
                  COALESCE(AVG(CASE WHEN s.status = 1 THEN s.total_amount END), 0),
                  COUNT(CASE WHEN s.status = 0 THEN 1 END),
                  COUNT(CASE WHEN s.status = 1 THEN 1 END),
                  COUNT(CASE WHEN s.status = 2 THEN 1 END)
                FROM sales s
                WHERE s.created_at >= :fromDate AND s.created_at < :toDate
                """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("fromDate", toStartOfDay(from));
        query.setParameter("toDate", toEndOfDay(to));

        Object[] row = (Object[]) query.getSingleResult();

        return new SalesSummary(
                toLong(row[0]),
                toBigDecimal(row[1]),
                toBigDecimal(row[2]).setScale(2, RoundingMode.HALF_UP),
                toLong(row[3]),
                toLong(row[4]),
                toLong(row[5])
        );
    }

    @Override
    public List<TopProduct> getTopProducts(int limit, LocalDate from, LocalDate to) {
        String sql = """
                SELECT sd.product_id, p.name, SUM(sd.quantity), SUM(sd.subtotal)
                FROM sale_datails sd
                JOIN sales s ON s.id = sd.sale_id
                JOIN products p ON p.id = sd.product_id AND p.deleted_at IS NULL
                WHERE s.status = 1
                  AND s.created_at >= :fromDate AND s.created_at < :toDate
                GROUP BY sd.product_id, p.name
                ORDER BY SUM(sd.subtotal) DESC
                LIMIT :lim
                """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("fromDate", toStartOfDay(from));
        query.setParameter("toDate", toEndOfDay(to));
        query.setParameter("lim", limit);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<TopProduct> results = new ArrayList<>();
        for (Object[] row : rows) {
            results.add(new TopProduct(
                    toLong(row[0]),
                    (String) row[1],
                    toLong(row[2]),
                    toBigDecimal(row[3])
            ));
        }
        return results;
    }

    @Override
    public List<TopClient> getTopClients(int limit, LocalDate from, LocalDate to) {
        String sql = """
                SELECT c.id, c.name, c.email, COUNT(s.id), COALESCE(SUM(s.total_amount), 0)
                FROM sales s
                JOIN clients c ON c.id = s.client_id AND c.deleted_at IS NULL
                WHERE s.status = 1
                  AND s.created_at >= :fromDate AND s.created_at < :toDate
                GROUP BY c.id, c.name, c.email
                ORDER BY SUM(s.total_amount) DESC
                LIMIT :lim
                """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("fromDate", toStartOfDay(from));
        query.setParameter("toDate", toEndOfDay(to));
        query.setParameter("lim", limit);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<TopClient> results = new ArrayList<>();
        for (Object[] row : rows) {
            results.add(new TopClient(
                    toLong(row[0]),
                    (String) row[1],
                    (String) row[2],
                    toLong(row[3]),
                    toBigDecimal(row[4])
            ));
        }
        return results;
    }

    @Override
    public List<SalesByCategory> getSalesByCategory(LocalDate from, LocalDate to) {
        String sql = """
                SELECT cat.id, cat.name, SUM(sd.quantity), SUM(sd.subtotal)
                FROM sale_datails sd
                JOIN sales s ON s.id = sd.sale_id
                JOIN products p ON p.id = sd.product_id AND p.deleted_at IS NULL
                JOIN categories cat ON cat.id = p.category_id
                WHERE s.status = 1
                  AND s.created_at >= :fromDate AND s.created_at < :toDate
                GROUP BY cat.id, cat.name
                ORDER BY SUM(sd.subtotal) DESC
                """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("fromDate", toStartOfDay(from));
        query.setParameter("toDate", toEndOfDay(to));

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<SalesByCategory> results = new ArrayList<>();
        for (Object[] row : rows) {
            results.add(new SalesByCategory(
                    toLong(row[0]),
                    (String) row[1],
                    toLong(row[2]),
                    toBigDecimal(row[3])
            ));
        }
        return results;
    }

    @Override
    public List<SalesByBrand> getSalesByBrand(LocalDate from, LocalDate to) {
        String sql = """
                SELECT b.id, b.name, SUM(sd.quantity), SUM(sd.subtotal)
                FROM sale_datails sd
                JOIN sales s ON s.id = sd.sale_id
                JOIN products p ON p.id = sd.product_id AND p.deleted_at IS NULL
                JOIN brands b ON b.id = p.brand_id
                WHERE s.status = 1
                  AND s.created_at >= :fromDate AND s.created_at < :toDate
                GROUP BY b.id, b.name
                ORDER BY SUM(sd.subtotal) DESC
                """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("fromDate", toStartOfDay(from));
        query.setParameter("toDate", toEndOfDay(to));

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<SalesByBrand> results = new ArrayList<>();
        for (Object[] row : rows) {
            results.add(new SalesByBrand(
                    toLong(row[0]),
                    (String) row[1],
                    toLong(row[2]),
                    toBigDecimal(row[3])
            ));
        }
        return results;
    }

    @Override
    public InventoryValue getInventoryValue() {
        String sql = """
                SELECT
                  COUNT(*),
                  COALESCE(SUM(stock), 0),
                  COALESCE(SUM(stock * price), 0),
                  COUNT(CASE WHEN stock <= min_stock AND stock > 0 AND min_stock > 0 THEN 1 END),
                  COUNT(CASE WHEN stock = 0 THEN 1 END)
                FROM products
                WHERE status = 1 AND deleted_at IS NULL
                """;

        Object[] row = (Object[]) em.createNativeQuery(sql).getSingleResult();

        return new InventoryValue(
                toLong(row[0]),
                toLong(row[1]),
                toBigDecimal(row[2]).setScale(2, RoundingMode.HALF_UP),
                toLong(row[3]),
                toLong(row[4])
        );
    }

    @Override
    public List<RevenueTimePoint> getRevenueOverTime(String period, LocalDate from, LocalDate to) {
        String dateExpr = switch (period.toUpperCase()) {
            case "DAILY" -> "DATE(s.created_at)";
            case "WEEKLY" -> "DATE(s.created_at - INTERVAL (WEEKDAY(s.created_at)) DAY)";
            case "MONTHLY" -> "DATE_FORMAT(s.created_at, '%Y-%m')";
            default -> "DATE(s.created_at)";
        };

        String sql = String.format("""
                SELECT %s AS period_label, COALESCE(SUM(s.total_amount), 0), COUNT(*)
                FROM sales s
                WHERE s.status = 1
                  AND s.created_at >= :fromDate AND s.created_at < :toDate
                GROUP BY period_label
                ORDER BY period_label ASC
                """, dateExpr);

        Query query = em.createNativeQuery(sql);
        query.setParameter("fromDate", toStartOfDay(from));
        query.setParameter("toDate", toEndOfDay(to));

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<RevenueTimePoint> results = new ArrayList<>();
        for (Object[] row : rows) {
            results.add(new RevenueTimePoint(
                    row[0].toString(),
                    toBigDecimal(row[1]),
                    toLong(row[2])
            ));
        }
        return results;
    }

    // ── Helpers ──────────────────────────────────────────────────

    private LocalDateTime toStartOfDay(LocalDate date) {
        return date != null ? date.atStartOfDay() : LocalDate.of(2000, 1, 1).atStartOfDay();
    }

    private LocalDateTime toEndOfDay(LocalDate date) {
        return date != null ? date.atTime(LocalTime.MAX) : LocalDate.of(2099, 12, 31).atTime(LocalTime.MAX);
    }

    private Long toLong(Object value) {
        if (value == null) return 0L;
        return ((Number) value).longValue();
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal bd) return bd;
        return BigDecimal.valueOf(((Number) value).doubleValue());
    }
}
