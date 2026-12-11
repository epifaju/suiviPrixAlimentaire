package com.foodprice.service;

import com.foodprice.dto.phase2.ForecastPointDto;
import com.foodprice.dto.phase2.PriceForecastResponse;
import com.foodprice.dto.price.MarketRefDto;
import com.foodprice.dto.price.ProductRefDto;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.exception.BusinessException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.PriceConsultationRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.consultation.PriceHistoryProjection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PriceForecastService {

    private static final int MIN_POINTS = 4;
    private static final int DEFAULT_HORIZON = 14;

    private final PriceConsultationRepository consultationRepository;
    private final ProductRepository productRepository;
    private final MarketRepository marketRepository;

    public PriceForecastService(
            PriceConsultationRepository consultationRepository,
            ProductRepository productRepository,
            MarketRepository marketRepository) {
        this.consultationRepository = consultationRepository;
        this.productRepository = productRepository;
        this.marketRepository = marketRepository;
    }

    @Transactional(readOnly = true)
    public PriceForecastResponse forecast(Long productId, Long marketId, Integer horizonDays) {
        int horizon = horizonDays != null && horizonDays > 0 ? Math.min(horizonDays, 30) : DEFAULT_HORIZON;
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId, "PRODUCT_NOT_FOUND"));
        Market market = marketRepository.findById(marketId)
                .orElseThrow(() -> new ResourceNotFoundException("Market not found: " + marketId, "MARKET_NOT_FOUND"));

        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(90);
        List<PriceHistoryProjection> history = consultationRepository.findPriceHistory(productId, marketId, from, to);

        if (history.size() < MIN_POINTS) {
            throw new BusinessException(
                    "Insufficient history for forecast (need at least " + MIN_POINTS + " daily points)",
                    "FORECAST_INSUFFICIENT_HISTORY"
            );
        }

        List<BigDecimal> series = history.stream()
                .map(PriceHistoryProjection::getAvgPrice)
                .toList();
        int n = series.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            double y = series.get(i).doubleValue();
            sumX += i;
            sumY += y;
            sumXY += i * y;
            sumX2 += (double) i * i;
        }
        double denom = n * sumX2 - sumX * sumX;
        double slope = denom == 0 ? 0 : (n * sumXY - sumX * sumY) / denom;
        double intercept = (sumY - slope * sumX) / n;

        BigDecimal current = series.get(n - 1);
        double forecastVal = intercept + slope * (n - 1 + horizon);
        BigDecimal forecastPrice = BigDecimal.valueOf(Math.max(forecastVal, 0))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal variation = current.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : forecastPrice.subtract(current)
                        .divide(current, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(1, RoundingMode.HALF_UP);

        List<ForecastPointDto> points = new ArrayList<>();
        int start = Math.max(0, history.size() - 8);
        for (int i = start; i < history.size(); i++) {
            PriceHistoryProjection row = history.get(i);
            points.add(new ForecastPointDto(row.getPriceDate(), row.getAvgPrice(), false));
        }
        points.add(new ForecastPointDto(to.plusDays(horizon), forecastPrice, true));

        ProductRefDto productRef = new ProductRefDto(
                product.getId(),
                product.getName(),
                product.getNamePt(),
                product.getCategory(),
                product.getCategoryPt(),
                product.getDefaultUnit()
        );
        MarketRefDto marketRef = new MarketRefDto(
                market.getId(),
                market.getName(),
                market.getMarketType().name(),
                market.getCity().getName()
        );

        return new PriceForecastResponse(
                productRef,
                marketRef,
                horizon,
                current,
                forecastPrice,
                variation,
                "LINEAR_REGRESSION",
                points
        );
    }
}
