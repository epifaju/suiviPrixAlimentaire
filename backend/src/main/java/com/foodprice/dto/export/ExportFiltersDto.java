// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/export/ExportFiltersDto.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Filtres communs pour exports CSV / PDF
// ============================================================
package com.foodprice.dto.export;

import java.time.LocalDate;

public record ExportFiltersDto(
        LocalDate dateFrom,
        LocalDate dateTo,
        Long productId,
        Long marketId,
        Long cityId,
        String status
) {
}
