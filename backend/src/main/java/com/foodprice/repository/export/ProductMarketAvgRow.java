// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/export/ProductMarketAvgRow.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Prix moyen par produit et marché (rapport PDF)
// ============================================================
package com.foodprice.repository.export;

import java.math.BigDecimal;

public record ProductMarketAvgRow(
        String productName,
        String marketName,
        String cityName,
        BigDecimal avgPrice,
        long entryCount
) {
}
