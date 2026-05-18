// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/basket/BasketResponse.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.dto.basket;

import java.time.Instant;
import java.util.List;

public record BasketResponse(
        Long id,
        String name,
        Long userId,
        List<BasketItemDto> items,
        Instant createdAt,
        Instant updatedAt
) {
}
