// ============================================================
// Fichier : backend/src/main/java/com/foodprice/config/JwtConfig.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Propriétés de configuration JWT (app.jwt)
// ============================================================
package com.foodprice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtConfig(
        String secret,
        long accessExpiration,
        long refreshExpiration
) {
}
