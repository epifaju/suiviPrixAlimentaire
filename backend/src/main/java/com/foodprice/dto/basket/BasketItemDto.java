// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/basket/BasketItemDto.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.dto.basket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BasketItemDto(
        @NotNull Long productId,
        @NotBlank String productName,
        @NotNull @Positive BigDecimal quantity,
        @NotBlank String unit
) {
}
