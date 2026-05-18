// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/UserRepository.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Accès données utilisateurs
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
