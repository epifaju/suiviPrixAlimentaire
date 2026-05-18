// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/push/PushSubscriptionRequest.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.dto.push;

import jakarta.validation.constraints.NotBlank;

public record PushSubscriptionRequest(
        @NotBlank String endpoint,
        @NotBlank String p256dhKey,
        @NotBlank String authKey,
        String userAgent
) {
}
