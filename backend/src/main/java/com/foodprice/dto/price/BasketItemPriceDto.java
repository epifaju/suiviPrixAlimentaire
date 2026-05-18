// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/BasketItemPriceDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Détail prix d'une ligne de panier sur un marché
// ============================================================
package com.foodprice.dto.price;

import java.math.BigDecimal;

public record BasketItemPriceDto(
        Long productId,
        String productName,
        BigDecimal quantity,
        String unit,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        boolean available
) {
}
