// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/ProductRefDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Référence produit légère pour les réponses consultation
// ============================================================
package com.foodprice.dto.price;

public record ProductRefDto(
        Long id,
        String name,
        String namePt,
        String category,
        String categoryPt,
        String defaultUnit
) {
}
