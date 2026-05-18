// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/auth/AuthResponse.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : DTO réponse authentification (tokens + utilisateur)
// ============================================================
package com.foodprice.dto.auth;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserSummaryDto user
) {
    public AuthResponse(String accessToken, String refreshToken, long expiresIn, UserSummaryDto user) {
        this(accessToken, refreshToken, "Bearer", expiresIn, user);
    }
}
