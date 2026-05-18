// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/ValidationRuleResponse.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : DTO réponse règle de validation
// ============================================================
package com.foodprice.dto.price;

import java.math.BigDecimal;
import java.time.Instant;

public record ValidationRuleResponse(
        Long id,
        Long productId,
        String productName,
        String ruleType,
        BigDecimal thresholdPct,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String description,
        boolean isActive,
        Instant createdAt
) {
}
