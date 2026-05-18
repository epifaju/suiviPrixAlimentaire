// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/PushSubscriptionRepository.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.PushSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PushSubscriptionRepository extends JpaRepository<PushSubscription, Long> {

    List<PushSubscription> findByUserId(Long userId);

    Optional<PushSubscription> findByEndpoint(String endpoint);

    void deleteByEndpoint(String endpoint);
}
