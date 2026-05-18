// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/BasketCompareRequest.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Corps de requête comparaison de panier
// ============================================================
package com.foodprice.dto.price;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BasketCompareRequest(
        @NotNull Long cityId,
        @NotEmpty @Valid List<BasketItemRequest> items
) {
}
