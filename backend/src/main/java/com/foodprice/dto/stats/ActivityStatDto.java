// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/stats/ActivityStatDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Statistique d'activité (top produits / marchés)
// ============================================================
package com.foodprice.dto.stats;

public record ActivityStatDto(
        Long id,
        String name,
        long entryCount
) {
}
