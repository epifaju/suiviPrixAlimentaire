// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/ValidationRuleRequest.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : DTO création / mise à jour d'une règle
// ============================================================
package com.foodprice.dto.price;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ValidationRuleRequest(
        Long productId,
        @NotBlank String ruleType,
        @NotNull BigDecimal thresholdPct,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String description,
        Boolean isActive
) {
}
