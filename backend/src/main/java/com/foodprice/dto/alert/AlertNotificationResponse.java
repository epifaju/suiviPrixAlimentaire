// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/alert/AlertNotificationResponse.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.dto.alert;

import java.math.BigDecimal;
import java.time.Instant;

public record AlertNotificationResponse(
        Long id,
        Long alertId,
        String productName,
        Instant triggeredAt,
        BigDecimal priceValue,
        String channel,
        boolean sent
) {
}
