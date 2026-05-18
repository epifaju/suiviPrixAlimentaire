// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/CollectorAssignmentRepository.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Accès données assignations collecteurs
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.CollectorAssignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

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
}
