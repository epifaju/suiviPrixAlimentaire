// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/StatisticsService.java
// Étape   : 6 – Consultation prix & statistiques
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
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final StatisticsRepository statisticsRepository;

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public DashboardStatsDto getDashboardStats() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(6);

        List<ActivityStatDto> topProducts = statisticsRepository.findTopProductsByActivity(weekAgo, today).stream()
                .map(this::toActivityStat)
                .toList();

        List<ActivityStatDto> topMarkets = statisticsRepository.findTopMarketsByActivity(weekAgo, today).stream()
                .map(this::toActivityStat)
                .toList();

        BigDecimal approvalRate = statisticsRepository.approvalRateBetween(weekAgo, today);
        if (approvalRate == null) {
            approvalRate = BigDecimal.ZERO;
        }

        return new DashboardStatsDto(
                statisticsRepository.countEntriesOnDate(today),
                statisticsRepository.countPendingValidations(),
                statisticsRepository.countAnomalies(),
                approvalRate,
                statisticsRepository.countActiveCollectors(weekAgo, today),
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
