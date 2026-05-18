// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/ValidationResponse.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : DTO historique de validation d'un relevé
// ============================================================
package com.foodprice.dto.price;

import com.foodprice.dto.auth.UserSummaryDto;

import java.math.BigDecimal;
import java.time.Instant;

public record ValidationResponse(
        Long id,
        UserSummaryDto validator,
        String action,
        String note,
        BigDecimal originalPrice,
        BigDecimal correctedPrice,
        Instant validatedAt
) {
}
