// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/CityRefDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Référence ville pour les réponses consultation
// ============================================================
package com.foodprice.dto.price;

public record CityRefDto(
        Long id,
        String name
) {
}
