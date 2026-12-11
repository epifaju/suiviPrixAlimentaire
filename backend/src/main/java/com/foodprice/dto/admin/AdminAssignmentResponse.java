// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/admin/AdminAssignmentResponse.java
// Étape   : P1 – Admin assignations CRUD
// Rôle    : DTO réponse assignation pour l'admin
// ============================================================
package com.foodprice.dto.admin;

import com.foodprice.dto.market.MarketResponse;

import java.time.Instant;
import java.time.LocalDate;

public record AdminAssignmentResponse(
        Long id,
        Long collectorId,
        String collectorName,
        String collectorEmail,
        MarketResponse market,
        LocalDate startDate,
        LocalDate endDate,
        boolean active,
        Instant createdAt
) {
}
