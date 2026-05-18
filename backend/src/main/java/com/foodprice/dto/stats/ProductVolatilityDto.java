// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/stats/ProductVolatilityDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Volatilité d'un produit sur 30 jours
// ============================================================
package com.foodprice.dto.stats;

import java.math.BigDecimal;

public record ProductVolatilityDto(
        Long productId,
        String productName,
        String category,
        BigDecimal volatilityPct,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal avgPrice
) {
}
