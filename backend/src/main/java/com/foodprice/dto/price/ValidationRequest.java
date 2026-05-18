// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/ValidationRequest.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : DTO action de validation (approve / reject / correct)
// ============================================================
package com.foodprice.dto.price;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record ValidationRequest(
        @NotBlank String action,
        String note,
        BigDecimal correctedPrice
) {
}
