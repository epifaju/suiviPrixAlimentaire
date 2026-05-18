// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/auth/RefreshTokenRequest.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : DTO requête de renouvellement de token
// ============================================================
package com.foodprice.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank String refreshToken
) {
}
