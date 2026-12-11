// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/product/ProductRequest.java
// Étape   : 4 – Produits, Marchés & Villes (+ imageUrl V18, exception NON_REGRESSION)
// Rôle    : DTO création / mise à jour produit
// ============================================================
package com.foodprice.dto.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProductRequest(
        @NotBlank String name,
        String namePt,
        @NotBlank String category,
        String categoryPt,
        @NotBlank String defaultUnit,
        String description,
        String descriptionPt,
        @Size(max = 500) String imageUrl,
        @Valid List<VariantDto> variants,
        Boolean isActive
) {
}
