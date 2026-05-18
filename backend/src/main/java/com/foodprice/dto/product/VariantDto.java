// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/product/VariantDto.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Variante de conditionnement produit
// ============================================================
package com.foodprice.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record VariantDto(
        @NotBlank String label,
        @NotBlank String unit,
        @Positive BigDecimal conversionFactor
) {
}
