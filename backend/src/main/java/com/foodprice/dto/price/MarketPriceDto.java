// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/MarketPriceDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Prix agrégé pour un marché à une date
// ============================================================
package com.foodprice.dto.price;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MarketPriceDto(
        Long marketId,
        String marketName,
        String marketType,
        String cityName,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal avgPrice,
        String unit,
        long entryCount,
        BigDecimal confidenceScore,
        LocalDate priceDate,
        BigDecimal lat,
        BigDecimal lng,
        Double distanceKm
) {
}
