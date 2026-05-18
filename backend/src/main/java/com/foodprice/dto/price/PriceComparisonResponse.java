// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/PriceComparisonResponse.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Comparaison des marchés pour un produit
// ============================================================
package com.foodprice.dto.price;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PriceComparisonResponse(
        ProductRefDto product,
        CityRefDto city,
        LocalDate priceDate,
        List<MarketPriceDto> markets,
        MarketPriceDto cheapestMarket,
        MarketPriceDto mostExpensive,
        BigDecimal savingsAmount,
        BigDecimal savingsPct
) {
}
