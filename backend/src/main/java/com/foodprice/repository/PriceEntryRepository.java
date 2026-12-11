// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/PriceEntryRepository.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Accès données relevés de prix
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.PriceEntry;
import com.foodprice.entity.enums.EntrySource;
import com.foodprice.entity.enums.EntryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PriceEntryRepository extends JpaRepository<PriceEntry, Long> {

    @EntityGraph(attributePaths = {"product", "market", "market.city", "collector"})
    @Query("SELECT pe FROM PriceEntry pe WHERE pe.id = :id")
    Optional<PriceEntry> findByIdWithDetails(@Param("id") Long id);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "collector"})
    Page<PriceEntry> findByCollector_IdAndStatus(Long collectorId, EntryStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "collector"})
    Page<PriceEntry> findByCollector_IdAndPriceDateBetween(
            Long collectorId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"product", "market", "market.city", "collector"})
    Page<PriceEntry> findByStatus(EntryStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "collector"})
    Page<PriceEntry> findByStatusAndSource(EntryStatus status, EntrySource source, Pageable pageable);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "collector"})
    Page<PriceEntry> findByStatusAndSourceAndConfidenceScoreLessThan(
            EntryStatus status,
            EntrySource source,
            BigDecimal threshold,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"product", "market", "market.city", "collector"})
    @Query("""
            SELECT pe FROM PriceEntry pe
            WHERE pe.status = com.foodprice.entity.enums.EntryStatus.PENDING
              AND pe.confidenceScore < :threshold
            ORDER BY pe.confidenceScore ASC, pe.createdAt ASC
            """)
    Page<PriceEntry> findAnomalies(@Param("threshold") BigDecimal threshold, Pageable pageable);

    @Query("""
            SELECT CASE WHEN COUNT(pe) > 0 THEN TRUE ELSE FALSE END
            FROM PriceEntry pe
            WHERE pe.product.id = :productId
              AND pe.market.id = :marketId
              AND pe.collector.id = :collectorId
              AND pe.priceDate = :priceDate
              AND pe.createdAt >= :since
            """)
    boolean existsRecentDuplicate(
            @Param("productId") Long productId,
            @Param("marketId") Long marketId,
            @Param("collectorId") Long collectorId,
            @Param("priceDate") LocalDate priceDate,
            @Param("since") Instant since
    );

    @Query("""
            SELECT pe.price FROM PriceEntry pe
            WHERE pe.product.id = :productId
              AND pe.market.id = :marketId
              AND pe.status = com.foodprice.entity.enums.EntryStatus.APPROVED
              AND pe.priceDate BETWEEN :fromDate AND :toDate
            """)
    List<BigDecimal> findApprovedPricesBetween(
            @Param("productId") Long productId,
            @Param("marketId") Long marketId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query("""
            SELECT COUNT(pe) FROM PriceEntry pe
            WHERE pe.collector.id = :userId
              AND pe.source = :source
              AND pe.createdAt >= :since
            """)
    long countByCollectorAndSourceSince(
            @Param("userId") Long userId,
            @Param("source") EntrySource source,
            @Param("since") Instant since
    );
}
