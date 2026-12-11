// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/StockShortageRepository.java
// Étape   : P1 – Stock shortages pagination
// Rôle    : Accès données signalements de rupture (listes + pages)
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.StockShortageReport;
import com.foodprice.entity.enums.ShortageStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StockShortageRepository extends JpaRepository<StockShortageReport, Long> {

    @EntityGraph(attributePaths = {"product", "market", "market.city", "reporter"})
    List<StockShortageReport> findByStatusOrderByReportedAtDesc(ShortageStatus status);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "reporter"})
    List<StockShortageReport> findByMarket_IdAndStatusOrderByReportedAtDesc(Long marketId, ShortageStatus status);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "reporter"})
    List<StockShortageReport> findByMarket_City_IdAndStatusOrderByReportedAtDesc(Long cityId, ShortageStatus status);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "reporter"})
    @Query(
            value = """
                    SELECT s FROM StockShortageReport s
                    WHERE s.status = :status
                      AND (:marketId IS NULL OR s.market.id = :marketId)
                      AND (:cityId IS NULL OR s.market.city.id = :cityId)
                    """,
            countQuery = """
                    SELECT COUNT(s) FROM StockShortageReport s
                    WHERE s.status = :status
                      AND (:marketId IS NULL OR s.market.id = :marketId)
                      AND (:cityId IS NULL OR s.market.city.id = :cityId)
                    """
    )
    Page<StockShortageReport> findFiltered(
            @Param("marketId") Long marketId,
            @Param("cityId") Long cityId,
            @Param("status") ShortageStatus status,
            Pageable pageable
    );
}
