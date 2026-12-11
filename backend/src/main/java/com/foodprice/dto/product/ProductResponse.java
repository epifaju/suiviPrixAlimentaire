// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/product/ProductResponse.java
// Étape   : 4 – Produits, Marchés & Villes (+ imageUrl V18, exception NON_REGRESSION)
// Rôle    : DTO réponse produit
// ============================================================
package com.foodprice.dto.product;

import java.time.Instant;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String namePt,
        String category,
        String categoryPt,
        String defaultUnit,
        List<VariantDto> variants,
        String description,
        String descriptionPt,
        String imageUrl,
        boolean isActive,
        Instant createdAt
) {
}
