// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/stats/DashboardStatsDto.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Indicateurs du tableau de bord admin
// ============================================================
package com.foodprice.dto.stats;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStatsDto(
        long totalEntriesToday,
        long pendingValidations,
        long anomaliesCount,
        BigDecimal approvalRate,
        long activeCollectors,
        List<ActivityStatDto> topProductsByActivity,
        List<ActivityStatDto> topMarketsByActivity,
        long priceAlerts
) {
}
