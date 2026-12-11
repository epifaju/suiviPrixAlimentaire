// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/StatisticsRepository.java
// Étape   : P2 – KPIs pilote (agrégats dashboard)
// Rôle    : Requêtes natives pour le tableau de bord admin
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.PriceEntry;
import com.foodprice.repository.consultation.ActivityCountProjection;
import com.foodprice.repository.consultation.PriceHeatmapProjection;
import com.foodprice.repository.consultation.ProductVolatilityProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public interface StatisticsRepository extends JpaRepository<PriceEntry, Long> {

    @Query(value = """
            SELECT COUNT(*) FROM price_entries
            WHERE price_date = :date
            """, nativeQuery = true)
    long countEntriesOnDate(@Param("date") LocalDate date);

    @Query(value = """
            SELECT COUNT(*) FROM price_entries
            WHERE status = 'PENDING'
            """, nativeQuery = true)
    long countPendingValidations();

    @Query(value = """
            SELECT COUNT(*) FROM price_entries
            WHERE status = 'PENDING' AND confidence_score < 0.5
            """, nativeQuery = true)
    long countAnomalies();

    @Query(value = """
            SELECT CASE
                WHEN COUNT(*) FILTER (WHERE status IN ('APPROVED', 'REJECTED', 'CORRECTED')) = 0 THEN 0
                ELSE ROUND(
                    100.0 * COUNT(*) FILTER (WHERE status = 'APPROVED')
                    / COUNT(*) FILTER (WHERE status IN ('APPROVED', 'REJECTED', 'CORRECTED')),
                    2
                )
            END
            FROM price_entries
            WHERE price_date BETWEEN :fromDate AND :toDate
            """, nativeQuery = true)
    BigDecimal approvalRateBetween(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

    @Query(value = """
            SELECT COUNT(DISTINCT collector_id) FROM price_entries
            WHERE price_date BETWEEN :fromDate AND :toDate
            """, nativeQuery = true)
    long countActiveCollectors(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

    /**
     * Marchés actifs le jour donné : distinct {@code market_id} ayant au moins
     * un relevé (tous statuts) sur {@code price_date = :date}.
     */
    @Query(value = """
            SELECT COUNT(DISTINCT market_id) FROM price_entries
            WHERE price_date = :date
            """, nativeQuery = true)
    long countActiveMarketsOnDate(@Param("date") LocalDate date);

    /**
     * WAU : utilisateurs distincts avec au moins une ligne {@code audit_logs}
     * depuis {@code :since} ({@code user_id} non null).
     */
    @Query(value = """
            SELECT COUNT(DISTINCT user_id) FROM audit_logs
            WHERE user_id IS NOT NULL
              AND created_at >= :since
            """, nativeQuery = true)
    long countDistinctUsersWithAuditSince(@Param("since") Instant since);

    @Query(value = """
            SELECT COUNT(*) FROM alert_notifications
            WHERE CAST(triggered_at AS DATE) = :date
            """, nativeQuery = true)
    long countAlertNotificationsOnDate(@Param("date") LocalDate date);

    @Query(value = """
            SELECT p.id AS entityId,
                   p.name AS entityName,
                   COUNT(pe.id) AS entryCount
            FROM price_entries pe
            INNER JOIN products p ON p.id = pe.product_id
            WHERE pe.price_date BETWEEN :fromDate AND :toDate
            GROUP BY p.id, p.name
            ORDER BY COUNT(pe.id) DESC
            LIMIT 5
            """, nativeQuery = true)
    java.util.List<ActivityCountProjection> findTopProductsByActivity(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query(value = """
            SELECT m.id AS entityId,
                   m.name AS entityName,
                   COUNT(pe.id) AS entryCount
            FROM price_entries pe
            INNER JOIN markets m ON m.id = pe.market_id
            WHERE pe.price_date BETWEEN :fromDate AND :toDate
            GROUP BY m.id, m.name
            ORDER BY COUNT(pe.id) DESC
            LIMIT 5
            """, nativeQuery = true)
    java.util.List<ActivityCountProjection> findTopMarketsByActivity(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query(value = """
            SELECT p.id AS productId,
                   p.name AS productName,
                   p.category AS category,
                   CASE
                       WHEN AVG(pe.price) = 0 THEN 0
                       ELSE ROUND(
                           ((MAX(pe.price) - MIN(pe.price)) / AVG(pe.price)) * 100,
                           2
                       )
                   END AS volatilityPct,
                   MIN(pe.price) AS minPrice,
                   MAX(pe.price) AS maxPrice,
                   AVG(pe.price) AS avgPrice
            FROM price_entries pe
            INNER JOIN products p ON p.id = pe.product_id
            WHERE pe.status = 'APPROVED'
              AND pe.price_date BETWEEN :fromDate AND :toDate
            GROUP BY p.id, p.name, p.category
            HAVING COUNT(DISTINCT pe.price_date) >= 2
            ORDER BY volatilityPct DESC
            """,
            countQuery = """
            SELECT COUNT(*) FROM (
                SELECT p.id
                FROM price_entries pe
                INNER JOIN products p ON p.id = pe.product_id
                WHERE pe.status = 'APPROVED'
                  AND pe.price_date BETWEEN :fromDate AND :toDate
                GROUP BY p.id
                HAVING COUNT(DISTINCT pe.price_date) >= 2
            ) sub
            """,
            nativeQuery = true)
    Page<ProductVolatilityProjection> findMostVolatileProducts(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            Pageable pageable
    );

    @Query(value = """
            SELECT p.id AS productId,
                   p.name AS productName,
                   p.name_pt AS namePt,
                   m.id AS marketId,
                   m.name AS marketName,
                   ROUND(AVG(pe.price), 2) AS avgPrice
            FROM price_entries pe
            INNER JOIN products p ON p.id = pe.product_id
            INNER JOIN markets m ON m.id = pe.market_id
            WHERE pe.status = 'APPROVED'
              AND pe.price_date BETWEEN :fromDate AND :toDate
              AND (:cityId IS NULL OR m.city_id = :cityId)
            GROUP BY p.id, p.name, p.name_pt, m.id, m.name
            ORDER BY p.name, m.name
            """, nativeQuery = true)
    java.util.List<PriceHeatmapProjection> findPriceHeatmap(
            @Param("cityId") Long cityId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}
