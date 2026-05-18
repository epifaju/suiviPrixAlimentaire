// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/PriceEntryRequest.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : DTO création d'un relevé de prix
// ============================================================
package com.foodprice.dto.price;

import com.foodprice.validation.ValidPriceDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceEntryRequest(
        @NotNull Long productId,
        @NotNull Long marketId,
        @NotNull @Positive BigDecimal price,
        @NotBlank String unit,
        @NotNull @ValidPriceDate LocalDate priceDate,
        String comment,
        String photoUrl
) {
}
