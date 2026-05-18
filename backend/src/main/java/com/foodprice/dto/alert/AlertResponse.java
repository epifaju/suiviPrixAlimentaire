// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/alert/AlertResponse.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.dto.alert;

import com.foodprice.dto.price.CityRefDto;
import com.foodprice.dto.price.MarketRefDto;
import com.foodprice.dto.price.ProductRefDto;
import com.foodprice.entity.enums.ThresholdType;

import java.math.BigDecimal;
import java.time.Instant;

public record AlertResponse(
        Long id,
        ProductRefDto product,
        MarketRefDto market,
        CityRefDto city,
        ThresholdType thresholdType,
        BigDecimal thresholdValue,
        String channel,
        boolean isActive,
        Instant lastTriggered,
        Instant createdAt
) {
}
