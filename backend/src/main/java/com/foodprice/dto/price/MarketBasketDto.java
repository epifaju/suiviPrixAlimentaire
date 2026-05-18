// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/MarketBasketDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Coût total du panier sur un marché
// ============================================================
package com.foodprice.dto.price;

import java.math.BigDecimal;
import java.util.List;

public record MarketBasketDto(
        MarketRefDto market,
        BigDecimal totalCost,
        List<BasketItemPriceDto> items,
        int missingCount
) {
}
