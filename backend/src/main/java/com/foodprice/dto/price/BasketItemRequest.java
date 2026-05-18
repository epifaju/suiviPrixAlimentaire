// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/BasketItemRequest.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Ligne de panier pour comparaison multi-marchés
// ============================================================
package com.foodprice.dto.price;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BasketItemRequest(
        @NotNull Long productId,
        @NotNull @Positive BigDecimal quantity,
        @NotBlank String unit
) {
}
