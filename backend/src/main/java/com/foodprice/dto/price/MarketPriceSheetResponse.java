// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/MarketPriceSheetResponse.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Fiche prix du jour pour un marché
// ============================================================
package com.foodprice.dto.price;

import java.time.LocalDate;
import java.util.List;

public record MarketPriceSheetResponse(
        MarketRefDto market,
        LocalDate priceDate,
        List<MarketSheetProductDto> products
) {
}
