// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/CollectorAssignmentResponse.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : DTO assignation collecteur ↔ marché
// ============================================================
package com.foodprice.dto.price;

import com.foodprice.dto.market.MarketResponse;

import java.time.LocalDate;

public record CollectorAssignmentResponse(
        Long id,
        MarketResponse market,
        LocalDate startDate,
        LocalDate endDate,
        boolean active
) {
}
