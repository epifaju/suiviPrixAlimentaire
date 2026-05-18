// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/alert/AlertPriceRepository.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.repository.alert;

import com.foodprice.entity.PriceEntry;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface AlertPriceRepository extends Repository<PriceEntry, Long> {

    @Query(value = """
            SELECT AVG(pe.price)
            FROM price_entries pe
            INNER JOIN markets m ON m.id = pe.market_id
            WHERE pe.product_id = :productId
              AND pe.status = 'APPROVED'
              AND pe.price_date = :date
              AND (:marketId IS NULL OR pe.market_id = :marketId)
              AND (:cityId IS NULL OR m.city_id = :cityId)
            """, nativeQuery = true)
    BigDecimal findAvgPriceForAlert(
            @Param("productId") Long productId,
            @Param("marketId") Long marketId,
            @Param("cityId") Long cityId,
            @Param("date") LocalDate date
    );

    @Query(value = """
            SELECT AVG(pe.price)
            FROM price_entries pe
            INNER JOIN markets m ON m.id = pe.market_id
            WHERE pe.product_id = :productId
              AND pe.status = 'APPROVED'
              AND pe.price_date BETWEEN :fromDate AND :toDate
              AND (:marketId IS NULL OR pe.market_id = :marketId)
              AND (:cityId IS NULL OR m.city_id = :cityId)
            """, nativeQuery = true)
    BigDecimal findAvgPriceOverPeriod(
            @Param("productId") Long productId,
            @Param("marketId") Long marketId,
            @Param("cityId") Long cityId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}
