// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/AlertRepository.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Alert> findByIdAndUserId(Long id, Long userId);

    @Query("""
            SELECT a FROM Alert a
            JOIN FETCH a.user
            JOIN FETCH a.product
            LEFT JOIN FETCH a.market m
            LEFT JOIN FETCH m.city
            LEFT JOIN FETCH a.city
            WHERE a.active = true
            """)
    List<Alert> findAllActiveWithRelations();
}
