package com.foodprice.service;

import com.foodprice.dto.phase2.PriceHeatmapCellDto;
import com.foodprice.dto.phase2.PriceHeatmapResponse;
import com.foodprice.dto.phase2.PublicInsightsResponse;
import com.foodprice.dto.stats.ProductVolatilityDto;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.repository.StatisticsRepository;
import com.foodprice.repository.consultation.PriceHeatmapProjection;
import com.foodprice.repository.consultation.ProductVolatilityProjection;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PublicInsightsService {

    private final StatisticsRepository statisticsRepository;
    private final StockShortageService stockShortageService;

    public PublicInsightsService(
            StatisticsRepository statisticsRepository,
            StockShortageService stockShortageService) {
        this.statisticsRepository = statisticsRepository;
        this.stockShortageService = stockShortageService;
    }

    @Transactional(readOnly = true)
    public PublicInsightsResponse getPublicInsights() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(6);
        LocalDate volatilityFrom = today.minusDays(30);

        List<ProductVolatilityDto> volatileProducts = statisticsRepository
                .findMostVolatileProducts(volatilityFrom, today, PageRequest.of(0, 8))
                .map(this::toVolatilityDto)
                .getContent();

        BigDecimal approvalRate = statisticsRepository.approvalRateBetween(weekAgo, today);
        if (approvalRate == null) {
            approvalRate = BigDecimal.ZERO;
        }

        return new PublicInsightsResponse(
                statisticsRepository.countEntriesOnDate(today),
                approvalRate,
                volatileProducts,
                stockShortageService.list(null, null, ShortageStatus.REPORTED),
                "Indicative data — community entries require validation before publication."
        );
    }

    @Transactional(readOnly = true)
    public List<ProductVolatilityDto> getPublicVolatility(int limit) {
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(30);
        int size = Math.min(Math.max(limit, 1), 20);
        return statisticsRepository
                .findMostVolatileProducts(from, today, PageRequest.of(0, size))
                .map(this::toVolatilityDto)
                .getContent();
    }

    @Transactional(readOnly = true)
    public PriceHeatmapResponse getPriceHeatmap(Long cityId) {
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(7);
        List<PriceHeatmapProjection> rows = statisticsRepository.findPriceHeatmap(cityId, from, today);

        Map<Long, List<PriceHeatmapProjection>> byProduct = new HashMap<>();
        for (PriceHeatmapProjection row : rows) {
            byProduct.computeIfAbsent(row.getProductId(), k -> new ArrayList<>()).add(row);
        }

        List<PriceHeatmapCellDto> cells = new ArrayList<>();
        for (List<PriceHeatmapProjection> productRows : byProduct.values()) {
            BigDecimal min = productRows.stream()
                    .map(PriceHeatmapProjection::getAvgPrice)
                    .min(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
            BigDecimal max = productRows.stream()
                    .map(PriceHeatmapProjection::getAvgPrice)
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
            for (PriceHeatmapProjection row : productRows) {
                double intensity = computeIntensity(row.getAvgPrice(), min, max);
                cells.add(new PriceHeatmapCellDto(
                        row.getProductId(),
                        row.getProductName(),
                        row.getNamePt(),
                        row.getMarketId(),
                        row.getMarketName(),
                        row.getAvgPrice(),
                        intensity
                ));
            }
        }

        return new PriceHeatmapResponse(cityId, cells);
    }

    private double computeIntensity(BigDecimal price, BigDecimal min, BigDecimal max) {
        if (price == null) {
            return 0;
        }
        if (max.compareTo(min) == 0) {
            return 0.5;
        }
        return price.subtract(min)
                .divide(max.subtract(min), 4, RoundingMode.HALF_UP)
                .doubleValue();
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
