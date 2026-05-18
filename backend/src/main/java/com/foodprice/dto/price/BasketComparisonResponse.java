// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/BasketComparisonResponse.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Comparaison de panier entre marchés d'une ville
// ============================================================
package com.foodprice.dto.price;

import java.time.LocalDate;
import java.util.List;

public record BasketComparisonResponse(
        Long cityId,
        LocalDate priceDate,
        List<MarketBasketDto> markets,
        List<ProductRefDto> missingProducts
) {
}
