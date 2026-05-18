// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/MarketRepository.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Accès données marchés
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.Market;
import com.foodprice.entity.enums.MarketType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MarketRepository extends JpaRepository<Market, Long>, JpaSpecificationExecutor<Market> {

    Page<Market> findByCity_IdAndActive(Long cityId, Boolean active, Pageable pageable);

    Page<Market> findByCity_Id(Long cityId, Pageable pageable);

    Page<Market> findAllByMarketTypeAndActive(MarketType marketType, Boolean active, Pageable pageable);

    Page<Market> findAllByMarketType(MarketType marketType, Pageable pageable);

    Page<Market> findAllByActive(Boolean active, Pageable pageable);

    @Query("""
            SELECT m FROM Market m
            JOIN FETCH m.city
            WHERE m.id = :id
            """)
    java.util.Optional<Market> findByIdWithCity(@Param("id") Long id);

    @Query(value = """
            SELECT DISTINCT m.*
            FROM markets m
            INNER JOIN price_entries pe ON pe.market_id = m.id
            WHERE pe.product_id = :productId
              AND pe.price_date = :date
              AND pe.status = 'APPROVED'
              AND m.is_active = TRUE
            """, nativeQuery = true)
    List<Market> findMarketsWithPricesToday(
            @Param("productId") Long productId,
            @Param("date") LocalDate date
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM price_entries
            WHERE market_id = :marketId
              AND price_date = :date
              AND status = 'APPROVED'
            """, nativeQuery = true)
    long countApprovedPricesToday(@Param("marketId") Long marketId, @Param("date") LocalDate date);

    @Query("""
            SELECT m FROM Market m
            JOIN FETCH m.city
            WHERE m.active = TRUE
              AND m.lat IS NOT NULL
              AND m.lng IS NOT NULL
            """)
    List<Market> findAllActiveWithCoordinates();
}
