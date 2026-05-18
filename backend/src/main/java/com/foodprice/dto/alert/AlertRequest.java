// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/alert/AlertRequest.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.dto.alert;

import com.foodprice.entity.enums.ThresholdType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AlertRequest(
        @NotNull Long productId,
        Long marketId,
        Long cityId,
        @NotNull ThresholdType thresholdType,
        @NotNull @Positive BigDecimal thresholdValue,
        String channel,
        Boolean isActive
) {
    public String channelOrDefault() {
        return channel != null && !channel.isBlank() ? channel : "PUSH";
    }
}
