// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/stats/DashboardStatsDto.java
// Étape   : P2 – KPIs pilote (docs/PILOT.md §6)
// Rôle    : Indicateurs du tableau de bord admin / analyste
// ============================================================
package com.foodprice.dto.stats;

import java.math.BigDecimal;
import java.util.List;

/**
 * KPIs du dashboard admin.
 *
 * <p>Formules (fenêtre semaine = {@code [J-6, J]} inclus, alignée sur les top
 * produits/marchés et collecteurs actifs) :</p>
 * <ul>
 *   <li>{@code totalEntriesToday} — {@code COUNT(*)} sur {@code price_entries}
 *       où {@code price_date = J} (tous statuts).</li>
 *   <li>{@code approvalRate} — taux de validation (%) sur {@code [J-6, J]} :
 *       {@code ROUND(100 * N_APPROVED / N_TRAITES, 2)} où
 *       {@code N_APPROVED = COUNT(status = 'APPROVED')} et
 *       {@code N_TRAITES = COUNT(status IN ('APPROVED','REJECTED','CORRECTED'))}.
 *       Si {@code N_TRAITES = 0}, retourne {@code 0}. Les {@code PENDING} et
 *       brouillons sont exclus du dénominateur ; {@code CORRECTED} compte comme
 *       traité mais pas comme approuvé.</li>
 *   <li>{@code activeMarketsToday} — {@code COUNT(DISTINCT market_id)} sur
 *       {@code price_entries} où {@code price_date = J} (tous statuts).</li>
 *   <li>{@code weeklyActiveUsers} (WAU) — {@code COUNT(DISTINCT user_id)} sur
 *       {@code audit_logs} où {@code user_id IS NOT NULL} et
 *       {@code created_at >= début du jour J-6 (UTC)} (toute action audit,
 *       y compris {@code LOGIN_SUCCESS} / {@code LOGIN_FAILURE}).</li>
 * </ul>
 */
public record DashboardStatsDto(
        long totalEntriesToday,
        long pendingValidations,
        long anomaliesCount,
        BigDecimal approvalRate,
        long activeCollectors,
        long activeMarketsToday,
        long weeklyActiveUsers,
        List<ActivityStatDto> topProductsByActivity,
        List<ActivityStatDto> topMarketsByActivity,
        long priceAlerts
) {
}
