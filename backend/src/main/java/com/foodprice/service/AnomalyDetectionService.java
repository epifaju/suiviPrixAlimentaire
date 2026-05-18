// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/AnomalyDetectionService.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Score de confiance et détection de doublons
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.PriceEntryRequest;
import com.foodprice.entity.PriceEntry;
import com.foodprice.entity.ValidationRule;
import com.foodprice.repository.PriceEntryRepository;
import com.foodprice.repository.ValidationRuleRepository;
import com.foodprice.util.MedianUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnomalyDetectionService {

    private static final BigDecimal ANOMALY_THRESHOLD = new BigDecimal("0.5");

    private final PriceEntryRepository priceEntryRepository;
    private final ValidationRuleRepository validationRuleRepository;

    @Transactional(readOnly = true)
    public double computeConfidenceScore(PriceEntry entry) {
        LocalDate toDate = entry.getPriceDate();
        LocalDate fromDate = toDate.minusDays(7);

        List<BigDecimal> historicalPrices = priceEntryRepository.findApprovedPricesBetween(
                entry.getProduct().getId(),
                entry.getMarket().getId(),
                fromDate,
                toDate
        );

        double score = 1.0;
        BigDecimal median = MedianUtils.median(historicalPrices);
        if (median != null) {
            double deviationPct = MedianUtils.percentDeviation(entry.getPrice(), median);
            if (deviationPct > 50.0) {
                score = 0.3;
            } else if (deviationPct > 30.0) {
                score = 0.6;
            }
        }

        List<ValidationRule> rules = validationRuleRepository.findActiveRulesForProduct(entry.getProduct().getId());
        for (ValidationRule rule : rules) {
            if (violatesMinMax(entry.getPrice(), rule)) {
                score = Math.min(score, 0.2);
            }
        }

        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    @Transactional(readOnly = true)
    public boolean isDuplicate(PriceEntryRequest request, Long collectorId) {
        Instant since = Instant.now().minus(30, ChronoUnit.MINUTES);
        return priceEntryRepository.existsRecentDuplicate(
                request.productId(),
                request.marketId(),
                collectorId,
                request.priceDate(),
                since
        );
    }

    public static BigDecimal anomalyThreshold() {
        return ANOMALY_THRESHOLD;
    }

    private boolean violatesMinMax(BigDecimal price, ValidationRule rule) {
        if (rule.getMinPrice() != null && price.compareTo(rule.getMinPrice()) < 0) {
            return true;
        }
        if (rule.getMaxPrice() != null && price.compareTo(rule.getMaxPrice()) > 0) {
            return true;
        }
        return false;
    }
}
