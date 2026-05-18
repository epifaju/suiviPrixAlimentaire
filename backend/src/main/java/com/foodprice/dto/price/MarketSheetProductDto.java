// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/MarketSheetProductDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Prix d'un produit sur la fiche marché
// ============================================================
package com.foodprice.dto.price;

import java.math.BigDecimal;

public record MarketSheetProductDto(
        ProductRefDto product,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal avgPrice,
        String unit,
        long entryCount,
        BigDecimal confidenceScore
) {
}
