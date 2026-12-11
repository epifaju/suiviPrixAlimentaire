// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/StatisticsService.java
// Étape   : P2 – KPIs pilote (docs/PILOT.md §6)
// Rôle    : Statistiques tableau de bord et volatilité
// ============================================================
package com.foodprice.service;

import com.foodprice.common.PageResponse;
import com.foodprice.dto.stats.ActivityStatDto;
import com.foodprice.dto.stats.DashboardStatsDto;
import com.foodprice.dto.stats.ProductVolatilityDto;
import com.foodprice.repository.StatisticsRepository;
import com.foodprice.repository.consultation.ActivityCountProjection;
import com.foodprice.repository.consultation.ProductVolatilityProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final StatisticsRepository statisticsRepository;

    /**
     * KPIs dashboard admin / analyste (pilote §6).
     *
     * <p>{@code approvalRate} sur {@code [J-6, J]} :
     * {@code ROUND(100 * COUNT(APPROVED) / COUNT(APPROVED|REJECTED|CORRECTED), 2)} ;
     * {@code 0} si aucun relevé traité. Voir {@link DashboardStatsDto}.</p>
     */
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public DashboardStatsDto getDashboardStats() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = weekStartInclusive(today);
        Instant weekStartInstant = weekStartInstantUtc(today);

        List<ActivityStatDto> topProducts = statisticsRepository.findTopProductsByActivity(weekStart, today).stream()
                .map(this::toActivityStat)
                .toList();

        List<ActivityStatDto> topMarkets = statisticsRepository.findTopMarketsByActivity(weekStart, today).stream()
                .map(this::toActivityStat)
                .toList();

        return new DashboardStatsDto(
                statisticsRepository.countEntriesOnDate(today),
                statisticsRepository.countPendingValidations(),
                statisticsRepository.countAnomalies(),
                resolveApprovalRate(weekStart, today),
                statisticsRepository.countActiveCollectors(weekStart, today),
                statisticsRepository.countActiveMarketsOnDate(today),
                statisticsRepository.countDistinctUsersWithAuditSince(weekStartInstant),
                topProducts,
                topMarkets,
                statisticsRepository.countAlertNotificationsOnDate(today)
        );
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public PageResponse<ProductVolatilityDto> getMostVolatileProducts(Pageable pageable) {
        LocalDate today = LocalDate.now();
        LocalDate fromDate = today.minusDays(30);

        Page<ProductVolatilityDto> page = statisticsRepository
                .findMostVolatileProducts(fromDate, today, pageable)
                .map(this::toVolatilityDto);

        return PageResponse.from(page);
    }

    /**
     * Début inclusif de la fenêtre 7 jours calendaires : {@code J-6}.
     */
    static LocalDate weekStartInclusive(LocalDate today) {
        return today.minusDays(6);
    }

    /**
     * Instant UTC du début du jour {@code J-6} pour le WAU sur {@code audit_logs}.
     */
    static Instant weekStartInstantUtc(LocalDate today) {
        return weekStartInclusive(today).atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    /**
     * Taux d'approbation (%) sur {@code [fromDate, toDate]} ; {@code 0} si null / aucun traité.
     */
    private BigDecimal resolveApprovalRate(LocalDate fromDate, LocalDate toDate) {
        BigDecimal approvalRate = statisticsRepository.approvalRateBetween(fromDate, toDate);
        return approvalRate != null ? approvalRate : BigDecimal.ZERO;
    }

    private ActivityStatDto toActivityStat(ActivityCountProjection projection) {
        return new ActivityStatDto(
                projection.getEntityId(),
                projection.getEntityName(),
                projection.getEntryCount() != null ? projection.getEntryCount() : 0L
        );
    }

    private ProductVolatilityDto toVolatilityDto(ProductVolatilityProjection projection) {
        return new ProductVolatilityDto(
                projection.getProductId(),
                projection.getProductName(),
                projection.getCategory(),
                projection.getVolatilityPct(),
                projection.getMinPrice(),
                projection.getMaxPrice(),
                projection.getAvgPrice()
        );
    }
}
