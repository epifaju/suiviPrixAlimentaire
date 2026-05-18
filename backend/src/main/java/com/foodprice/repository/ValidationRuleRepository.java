// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/ValidationRuleRepository.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Accès données règles de validation
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.ValidationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ValidationRuleRepository extends JpaRepository<ValidationRule, Long> {

    List<ValidationRule> findAllByActiveTrue();

    @Query("""
            SELECT vr FROM ValidationRule vr
            WHERE vr.active = TRUE
              AND (vr.product IS NULL OR vr.product.id = :productId)
            """)
    List<ValidationRule> findActiveRulesForProduct(@Param("productId") Long productId);
}
