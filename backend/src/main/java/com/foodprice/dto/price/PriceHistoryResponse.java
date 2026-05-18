// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/PriceHistoryResponse.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Historique et tendance d'un produit sur un marché
// ============================================================
package com.foodprice.dto.price;

import com.foodprice.entity.enums.PriceTrend;

import java.math.BigDecimal;
import java.util.List;

public record PriceHistoryResponse(
        ProductRefDto product,
        MarketRefDto market,
        List<PriceHistoryPointDto> points,
        PriceTrend trend,
        BigDecimal variationPct,
        BigDecimal avgPrice,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        int periodDays
) {
}
