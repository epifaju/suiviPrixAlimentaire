// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/city/CityResponse.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : DTO réponse ville
// ============================================================
package com.foodprice.dto.city;

import java.time.Instant;

public record CityResponse(
        Long id,
        String name,
        String region,
        String countryCode,
        boolean isActive,
        Instant createdAt
) {
}
