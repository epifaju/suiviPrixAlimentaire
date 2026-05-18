// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/market/MarketResponse.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : DTO réponse marché
// ============================================================
package com.foodprice.dto.market;

import com.foodprice.entity.enums.MarketType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record MarketResponse(
        Long id,
        String name,
        CityDto city,
        String address,
        BigDecimal lat,
        BigDecimal lng,
        MarketType marketType,
        Map<String, String> schedule,
        boolean isActive,
        long priceCount,
        Instant createdAt
) {
}
