// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/PriceValidationRepository.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Accès données validations de prix
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.PriceValidation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PriceValidationRepository extends JpaRepository<PriceValidation, Long> {

    @EntityGraph(attributePaths = "validator")
    @Query("SELECT pv FROM PriceValidation pv WHERE pv.entry.id = :entryId ORDER BY pv.validatedAt ASC")
    List<PriceValidation> findAllByEntryId(@Param("entryId") Long entryId);
}
