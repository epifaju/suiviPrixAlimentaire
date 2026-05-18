// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/export/PriceExportRow.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Ligne agrégée pour export CSV / PDF
// ============================================================
package com.foodprice.repository.export;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceExportRow(
        LocalDate priceDate,
        String productName,
        String marketName,
        String cityName,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal avgPrice,
        long entryCount,
        BigDecimal avgConfidence,
        String collectorName
) {
}
