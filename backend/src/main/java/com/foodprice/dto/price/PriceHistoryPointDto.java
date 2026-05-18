// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/PriceHistoryPointDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Point d'historique journalier
// ============================================================
package com.foodprice.dto.price;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceHistoryPointDto(
        LocalDate date,
        BigDecimal avgPrice,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        long entryCount
) {
}
