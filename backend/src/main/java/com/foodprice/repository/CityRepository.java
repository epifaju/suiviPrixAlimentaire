// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/CityRepository.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Accès données villes
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CityRepository extends JpaRepository<City, Long> {

    List<City> findAllByActiveTrueOrderByNameAsc();
}
