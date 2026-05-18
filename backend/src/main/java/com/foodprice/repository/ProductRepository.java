// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/ProductRepository.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Accès données produits
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            SELECT p FROM Product p
            WHERE p.category = :category
              AND (:isActive IS NULL OR p.active = :isActive)
            """)
    Page<Product> findAllByCategoryAndIsActive(
            @Param("category") String category,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );

    Page<Product> findAllByCategory(String category, Pageable pageable);

    Page<Product> findAllByActive(Boolean active, Pageable pageable);

    @Query("""
            SELECT p FROM Product p
            WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR (p.namePt IS NOT NULL AND LOWER(p.namePt) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Product> searchByName(@Param("keyword") String keyword, Pageable pageable);

    @Query("""
            SELECT p FROM Product p
            WHERE (:category IS NULL OR p.category = :category)
              AND (:active IS NULL OR p.active = :active)
            """)
    Page<Product> findAllWithoutKeyword(
            @Param("category") String category,
            @Param("active") Boolean active,
            Pageable pageable
    );

    @Query("""
            SELECT p FROM Product p
            WHERE (:category IS NULL OR p.category = :category)
              AND (:active IS NULL OR p.active = :active)
              AND (
                    LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR (p.namePt IS NOT NULL AND LOWER(p.namePt) LIKE LOWER(CONCAT('%', :keyword, '%')))
                  )
            """)
    Page<Product> findAllFiltered(
            @Param("category") String category,
            @Param("active") Boolean active,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query(value = """
            SELECT DISTINCT p.*
            FROM products p
            INNER JOIN price_entries pe ON pe.product_id = p.id
            WHERE p.is_active = TRUE
              AND pe.price_date = :date
              AND pe.status = 'APPROVED'
            """, nativeQuery = true)
    List<Product> findAllActiveWithPricesToday(@Param("date") LocalDate date);

    @Query("""
            SELECT DISTINCT p.category AS category, p.categoryPt AS categoryPt
            FROM Product p
            WHERE p.active = TRUE
            ORDER BY p.category
            """)
    List<CategoryProjection> findDistinctActiveCategories();
}
