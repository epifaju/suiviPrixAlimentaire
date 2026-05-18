// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/PriceConsultationRepository.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Requêtes natives optimisées pour la consultation publique
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.PriceEntry;
import com.foodprice.repository.consultation.BasketMarketPriceProjection;
import com.foodprice.repository.consultation.MarketPriceTodayProjection;
import com.foodprice.repository.consultation.MarketProductPriceProjection;
import com.foodprice.repository.consultation.PriceHistoryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PriceConsultationRepository extends JpaRepository<PriceEntry, Long> {

    @Query(value = """
            SELECT m.id AS marketId,
                   m.name AS marketName,
                   CAST(m.market_type AS TEXT) AS marketType,
                   c.name AS cityName,
                   MIN(pe.price) AS minPrice,
                   MAX(pe.price) AS maxPrice,
                   AVG(pe.price) AS avgPrice,
                   pe.unit AS unit,
                   COUNT(*) AS entryCount,
                   AVG(pe.confidence_score) AS confidenceScore,
                   pe.price_date AS priceDate,
                   m.lat AS lat,
                   m.lng AS lng
            FROM price_entries pe
            INNER JOIN markets m ON m.id = pe.market_id
            INNER JOIN cities c ON c.id = m.city_id
            WHERE pe.status = 'APPROVED'
              AND pe.product_id = :productId
              AND pe.price_date = :date
              AND m.is_active = TRUE
              AND (:cityId IS NULL OR c.id = :cityId)
            GROUP BY m.id, m.name, m.market_type, c.name, pe.unit, pe.price_date, m.lat, m.lng
            ORDER BY AVG(pe.price) ASC
            """, nativeQuery = true)
    List<MarketPriceTodayProjection> findPricesToday(
            @Param("productId") Long productId,
            @Param("cityId") Long cityId,
            @Param("date") LocalDate date
    );

    @Query(value = """
            SELECT pe.price_date AS priceDate,
                   AVG(pe.price) AS avgPrice,
                   MIN(pe.price) AS minPrice,
                   MAX(pe.price) AS maxPrice,
                   COUNT(*) AS entryCount
            FROM price_entries pe
            WHERE pe.product_id = :productId
              AND pe.market_id = :marketId
              AND pe.status = 'APPROVED'
              AND pe.price_date BETWEEN :fromDate AND :toDate
            GROUP BY pe.price_date
            ORDER BY pe.price_date ASC
            """, nativeQuery = true)
    List<PriceHistoryProjection> findPriceHistory(
            @Param("productId") Long productId,
            @Param("marketId") Long marketId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query(value = """
            SELECT m.id AS marketId,
                   m.name AS marketName,
                   CAST(m.market_type AS TEXT) AS marketType,
                   c.name AS cityName,
                   MIN(pe.price) AS minPrice,
                   MAX(pe.price) AS maxPrice,
                   AVG(pe.price) AS avgPrice,
                   pe.unit AS unit,
                   COUNT(*) AS entryCount,
                   AVG(pe.confidence_score) AS confidenceScore,
                   pe.price_date AS priceDate,
                   m.lat AS lat,
                   m.lng AS lng
            FROM price_entries pe
            INNER JOIN markets m ON m.id = pe.market_id
            INNER JOIN cities c ON c.id = m.city_id
            WHERE pe.status = 'APPROVED'
              AND pe.product_id = :productId
              AND pe.price_date = :date
              AND m.is_active = TRUE
              AND (:cityId IS NULL OR c.id = :cityId)
            GROUP BY m.id, m.name, m.market_type, c.name, pe.unit, pe.price_date, m.lat, m.lng
            ORDER BY AVG(pe.price) ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<MarketPriceTodayProjection> findCheapestMarkets(
            @Param("productId") Long productId,
            @Param("cityId") Long cityId,
            @Param("date") LocalDate date,
            @Param("limit") int limit
    );

    @Query(value = """
            SELECT p.id AS productId,
                   p.name AS productName,
                   p.name_pt AS productNamePt,
                   p.category AS category,
                   p.category_pt AS categoryPt,
                   p.default_unit AS defaultUnit,
                   AVG(pe.price) AS avgPrice,
                   MIN(pe.price) AS minPrice,
                   MAX(pe.price) AS maxPrice,
                   pe.unit AS unit,
                   COUNT(*) AS entryCount,
                   AVG(pe.confidence_score) AS confidenceScore,
                   pe.price_date AS priceDate
            FROM price_entries pe
            INNER JOIN products p ON p.id = pe.product_id
            WHERE pe.market_id = :marketId
              AND pe.status = 'APPROVED'
              AND pe.price_date = :date
              AND p.is_active = TRUE
            GROUP BY p.id, p.name, p.name_pt, p.category, p.category_pt, p.default_unit, pe.unit, pe.price_date
            ORDER BY p.name ASC
            """, nativeQuery = true)
    List<MarketProductPriceProjection> findProductsWithLatestPrices(
            @Param("marketId") Long marketId,
            @Param("date") LocalDate date
    );

    @Query(value = """
            SELECT m.id AS marketId,
                   m.name AS marketName,
                   CAST(m.market_type AS TEXT) AS marketType,
                   c.name AS cityName,
                   p.id AS productId,
                   p.name AS productName,
                   AVG(pe.price) AS avgPrice,
                   pe.unit AS unit,
                   m.lat AS lat,
                   m.lng AS lng
            FROM price_entries pe
            INNER JOIN markets m ON m.id = pe.market_id
            INNER JOIN cities c ON c.id = m.city_id
            INNER JOIN products p ON p.id = pe.product_id
            WHERE pe.status = 'APPROVED'
              AND pe.price_date = :date
              AND m.is_active = TRUE
              AND (:cityId IS NULL OR c.id = :cityId)
              AND pe.product_id IN (:productIds)
            GROUP BY m.id, m.name, m.market_type, c.name, p.id, p.name, pe.unit, m.lat, m.lng
            ORDER BY m.name ASC, p.name ASC
            """, nativeQuery = true)
    List<BasketMarketPriceProjection> findBasketPricesForCity(
            @Param("productIds") List<Long> productIds,
            @Param("cityId") Long cityId,
            @Param("date") LocalDate date
    );
}
