// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/market/CityDto.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : DTO ville (imbriqué dans MarketResponse)
// ============================================================
package com.foodprice.dto.market;

public record CityDto(
        Long id,
        String name,
        String region,
        String countryCode
) {
}
