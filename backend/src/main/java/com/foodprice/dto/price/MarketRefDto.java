// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/MarketRefDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Référence marché légère pour les réponses consultation
// ============================================================
package com.foodprice.dto.price;

public record MarketRefDto(
        Long id,
        String name,
        String marketType,
        String cityName
) {
}
