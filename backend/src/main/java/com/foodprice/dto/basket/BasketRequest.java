// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/basket/BasketRequest.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.dto.basket;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BasketRequest(
        @NotBlank String name,
        @NotEmpty @Valid List<BasketItemDto> items
) {
}
