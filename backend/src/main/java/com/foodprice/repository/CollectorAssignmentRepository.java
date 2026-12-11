// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/CollectorAssignmentRepository.java
// Étape   : 5 – Saisie prix & validation / P1 admin CRUD
// Rôle    : Accès données assignations collecteurs
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.CollectorAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CollectorAssignmentRepository extends JpaRepository<CollectorAssignment, Long> {

    @EntityGraph(attributePaths = {"market", "market.city"})
    List<CollectorAssignment> findByCollector_IdAndActiveTrue(Long collectorId);

    @EntityGraph(attributePaths = {"market", "market.city"})
    @Query("""
            SELECT ca FROM CollectorAssignment ca
            WHERE ca.collector.id = :collectorId
              AND ca.active = TRUE
              AND ca.startDate <= :today
              AND (ca.endDate IS NULL OR ca.endDate >= :today)
            """)
    List<CollectorAssignment> findActiveForCollectorOnDate(
            @Param("collectorId") Long collectorId,
            @Param("today") LocalDate today
    );

    @EntityGraph(attributePaths = {"collector", "market", "market.city", "assignedBy"})
    @Query(
            value = """
                    SELECT ca FROM CollectorAssignment ca
                    WHERE (:collectorId IS NULL OR ca.collector.id = :collectorId)
                      AND (:marketId IS NULL OR ca.market.id = :marketId)
                      AND (:active IS NULL OR ca.active = :active)
                    """,
            countQuery = """
                    SELECT COUNT(ca) FROM CollectorAssignment ca
                    WHERE (:collectorId IS NULL OR ca.collector.id = :collectorId)
                      AND (:marketId IS NULL OR ca.market.id = :marketId)
                      AND (:active IS NULL OR ca.active = :active)
                    """
    )
    Page<CollectorAssignment> findFilteredForAdmin(
            @Param("collectorId") Long collectorId,
            @Param("marketId") Long marketId,
            @Param("active") Boolean active,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"collector", "market", "market.city", "assignedBy"})
    @Query("SELECT ca FROM CollectorAssignment ca WHERE ca.id = :id")
    Optional<CollectorAssignment> findDetailedById(@Param("id") Long id);
}
