// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/city/CityRequest.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : DTO création / mise à jour ville
// ============================================================
package com.foodprice.dto.city;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CityRequest(
        @NotBlank String name,
        String region,
        @NotBlank @Size(min = 3, max = 3) String countryCode,
        Boolean isActive
) {
}
