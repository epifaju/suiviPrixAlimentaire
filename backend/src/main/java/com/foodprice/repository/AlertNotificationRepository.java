// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/AlertNotificationRepository.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.AlertNotification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlertNotificationRepository extends JpaRepository<AlertNotification, Long> {

    @Query("""
            SELECT n FROM AlertNotification n
            JOIN FETCH n.alert a
            JOIN FETCH a.product
            WHERE a.user.id = :userId
            ORDER BY n.triggeredAt DESC
            """)
    List<AlertNotification> findRecentByUserId(@Param("userId") Long userId, Pageable pageable);
}
