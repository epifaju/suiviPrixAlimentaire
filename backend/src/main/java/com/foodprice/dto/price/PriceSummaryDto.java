// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/PriceSummaryDto.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Agrégat prix du jour par produit / marché
// ============================================================
package com.foodprice.dto.price;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record PriceSummaryDto(
        Long productId,
        String productName,
        Long marketId,
        String marketName,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal avgPrice,
        String unit,
        LocalDate priceDate,
        long entryCount,
        BigDecimal confidenceScore,
        Instant lastUpdated
) {
}
