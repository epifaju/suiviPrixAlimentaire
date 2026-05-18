// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/BasketRepository.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.Basket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BasketRepository extends JpaRepository<Basket, Long> {

    List<Basket> findByUserIdOrderByUpdatedAtDesc(Long userId);

    Optional<Basket> findByIdAndUserId(Long id, Long userId);
}
