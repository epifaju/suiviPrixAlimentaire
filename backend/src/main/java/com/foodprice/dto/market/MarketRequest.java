// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/market/MarketRequest.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : DTO création / mise à jour marché
// ============================================================
package com.foodprice.dto.market;

import com.foodprice.entity.enums.MarketType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;

public record MarketRequest(
        @NotBlank String name,
        @NotNull Long cityId,
        String address,
        BigDecimal lat,
        BigDecimal lng,
        MarketType marketType,
        Map<String, String> schedule,
        Boolean isActive
) {
}
