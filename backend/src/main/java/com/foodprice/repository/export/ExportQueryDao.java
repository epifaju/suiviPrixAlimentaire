// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/export/ExportQueryDao.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Requêtes natives filtrées pour exports
// ============================================================
package com.foodprice.repository.export;

import com.foodprice.dto.export.ExportFiltersDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ExportQueryDao {

    private static final String BASE_FROM = """
            FROM price_entries pe
            INNER JOIN products p ON p.id = pe.product_id
            INNER JOIN markets m ON m.id = pe.market_id
            INNER JOIN cities c ON c.id = m.city_id
            INNER JOIN users u ON u.id = pe.collector_id
            WHERE 1=1
            """;

    @PersistenceContext
    private EntityManager entityManager;

    public List<PriceExportRow> findExportRows(ExportFiltersDto filters) {
        String sql = """
                SELECT pe.price_date,
                       p.name,
                       m.name,
                       c.name,
                       MIN(pe.price),
                       MAX(pe.price),
                       AVG(pe.price),
                       COUNT(*),
                       AVG(pe.confidence_score),
                       u.full_name
                """ + BASE_FROM + buildFilterClause(filters) + """
                 GROUP BY pe.price_date, p.id, p.name, m.id, m.name, c.id, c.name, u.id, u.full_name
                 ORDER BY pe.price_date DESC, p.name, m.name
                """;

        Query query = entityManager.createNativeQuery(sql);
        bindFilters(query, filters);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();
        List<PriceExportRow> result = new ArrayList<>();
        for (Object[] row : rows) {
            result.add(new PriceExportRow(
                    toLocalDate(row[0]),
                    stringVal(row[1]),
                    stringVal(row[2]),
                    stringVal(row[3]),
                    toBigDecimal(row[4]),
                    toBigDecimal(row[5]),
                    toBigDecimal(row[6]),
                    toLong(row[7]),
                    toBigDecimal(row[8]),
                    stringVal(row[9])
            ));
        }
        return result;
    }

    public List<ProductMarketAvgRow> findAvgByProductAndMarket(ExportFiltersDto filters) {
        String sql = """
                SELECT p.name, m.name, c.name, AVG(pe.price), COUNT(*)
                """ + BASE_FROM + buildFilterClause(filters) + """
                 GROUP BY p.id, p.name, m.id, m.name, c.id, c.name
                 ORDER BY p.name, m.name
                """;

        Query query = entityManager.createNativeQuery(sql);
        bindFilters(query, filters);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();
        List<ProductMarketAvgRow> result = new ArrayList<>();
        for (Object[] row : rows) {
            result.add(new ProductMarketAvgRow(
                    stringVal(row[0]),
                    stringVal(row[1]),
                    stringVal(row[2]),
                    toBigDecimal(row[3]),
                    toLong(row[4])
            ));
        }
        return result;
    }

    public List<VolatileProductRow> findTopVolatile(ExportFiltersDto filters, int limit) {
        LocalDate to = filters.dateTo() != null ? filters.dateTo() : LocalDate.now();
        LocalDate from = filters.dateFrom() != null ? filters.dateFrom() : to.minusDays(30);

        String sql = """
                SELECT p.id, p.name, p.category,
                       CASE WHEN MIN(pe.price) = 0 THEN 0
                            ELSE ROUND(100.0 * (MAX(pe.price) - MIN(pe.price)) / MIN(pe.price), 2)
                       END AS volatility_pct,
                       MIN(pe.price), MAX(pe.price), AVG(pe.price)
                """ + BASE_FROM + """
                 AND pe.price_date BETWEEN :fromDate AND :toDate
                """ + cityFilterOnly(filters) + """
                 GROUP BY p.id, p.name, p.category
                 HAVING COUNT(*) >= 2
                 ORDER BY volatility_pct DESC NULLS LAST
                 LIMIT :limit
                """;

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("fromDate", from);
        query.setParameter("toDate", to);
        query.setParameter("limit", limit);
        if (filters.cityId() != null) {
            query.setParameter("cityId", filters.cityId());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();
        List<VolatileProductRow> result = new ArrayList<>();
        for (Object[] row : rows) {
            result.add(new VolatileProductRow(
                    toLong(row[0]),
                    stringVal(row[1]),
                    stringVal(row[2]),
                    toBigDecimal(row[3]),
                    toBigDecimal(row[4]),
                    toBigDecimal(row[5]),
                    toBigDecimal(row[6])
            ));
        }
        return result;
    }

    public ExportSummaryRow fetchSummary(ExportFiltersDto filters) {
        String sql = """
                SELECT COUNT(*),
                       COUNT(*) FILTER (WHERE pe.status = 'APPROVED'),
                       COUNT(*) FILTER (WHERE pe.status = 'PENDING'),
                       COUNT(DISTINCT pe.product_id),
                       COUNT(DISTINCT pe.market_id),
                       AVG(pe.price)
                """ + BASE_FROM + buildFilterClause(filters);

        Query query = entityManager.createNativeQuery(sql);
        bindFilters(query, filters);
        Object[] row = (Object[]) query.getSingleResult();
        return new ExportSummaryRow(
                toLong(row[0]),
                toLong(row[1]),
                toLong(row[2]),
                toLong(row[3]),
                toLong(row[4]),
                toBigDecimal(row[5])
        );
    }

    private String buildFilterClause(ExportFiltersDto filters) {
        StringBuilder clause = new StringBuilder();
        if (filters.dateFrom() != null) {
            clause.append(" AND pe.price_date >= :dateFrom");
        }
        if (filters.dateTo() != null) {
            clause.append(" AND pe.price_date <= :dateTo");
        }
        if (filters.productId() != null) {
            clause.append(" AND pe.product_id = :productId");
        }
        if (filters.marketId() != null) {
            clause.append(" AND pe.market_id = :marketId");
        }
        if (filters.cityId() != null) {
            clause.append(" AND m.city_id = :cityId");
        }
        if (filters.status() != null && !filters.status().isBlank()) {
            clause.append(" AND pe.status = CAST(:status AS entry_status)");
        }
        return clause.toString();
    }

    private String cityFilterOnly(ExportFiltersDto filters) {
        return filters.cityId() != null ? " AND m.city_id = :cityId" : "";
    }

    private void bindFilters(Query query, ExportFiltersDto filters) {
        if (filters.dateFrom() != null) {
            query.setParameter("dateFrom", filters.dateFrom());
        }
        if (filters.dateTo() != null) {
            query.setParameter("dateTo", filters.dateTo());
        }
        if (filters.productId() != null) {
            query.setParameter("productId", filters.productId());
        }
        if (filters.marketId() != null) {
            query.setParameter("marketId", filters.marketId());
        }
        if (filters.cityId() != null) {
            query.setParameter("cityId", filters.cityId());
        }
        if (filters.status() != null && !filters.status().isBlank()) {
            query.setParameter("status", filters.status().toUpperCase());
        }
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return LocalDate.parse(value.toString());
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(value.toString());
    }

    private String stringVal(Object value) {
        return value != null ? value.toString() : "";
    }

    public record ExportSummaryRow(
            long totalEntries,
            long approvedCount,
            long pendingCount,
            long distinctProducts,
            long distinctMarkets,
            BigDecimal globalAvgPrice
    ) {
    }

    public record VolatileProductRow(
            long productId,
            String productName,
            String category,
            BigDecimal volatilityPct,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal avgPrice
    ) {
    }
}
