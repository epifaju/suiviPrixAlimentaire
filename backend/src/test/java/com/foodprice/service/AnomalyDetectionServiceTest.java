// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/AnomalyDetectionServiceTest.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Tests unitaires détection d'anomalies
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.PriceEntryRequest;
import com.foodprice.entity.Market;
import com.foodprice.entity.PriceEntry;
import com.foodprice.entity.Product;
import com.foodprice.entity.ValidationRule;
import com.foodprice.repository.PriceEntryRepository;
import com.foodprice.repository.ValidationRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnomalyDetectionServiceTest {

    @Mock
    private PriceEntryRepository priceEntryRepository;

    @Mock
    private ValidationRuleRepository validationRuleRepository;

    @InjectMocks
    private AnomalyDetectionService anomalyDetectionService;

    @Test
    void should_return_low_score_when_deviation_exceeds_50_percent() {
        PriceEntry entry = buildEntry(new BigDecimal("160.00"));
        when(priceEntryRepository.findApprovedPricesBetween(eq(1L), eq(2L), any(), any()))
                .thenReturn(List.of(new BigDecimal("100.00"), new BigDecimal("102.00")));
        when(validationRuleRepository.findActiveRulesForProduct(1L)).thenReturn(List.of());

        double score = anomalyDetectionService.computeConfidenceScore(entry);

        assertThat(score).isEqualTo(0.3);
    }

    @Test
    void should_return_high_score_when_deviation_below_30_percent() {
        PriceEntry entry = buildEntry(new BigDecimal("120.00"));
        when(priceEntryRepository.findApprovedPricesBetween(eq(1L), eq(2L), any(), any()))
                .thenReturn(List.of(new BigDecimal("100.00"), new BigDecimal("105.00")));
        when(validationRuleRepository.findActiveRulesForProduct(1L)).thenReturn(List.of());

        double score = anomalyDetectionService.computeConfidenceScore(entry);

        assertThat(score).isEqualTo(1.0);
    }

    @Test
    void should_reduce_score_when_min_max_rule_is_violated() {
        PriceEntry entry = buildEntry(new BigDecimal("10.00"));
        when(priceEntryRepository.findApprovedPricesBetween(eq(1L), eq(2L), any(), any()))
                .thenReturn(List.of());

        ValidationRule rule = new ValidationRule();
        rule.setMinPrice(new BigDecimal("30.00"));
        rule.setMaxPrice(new BigDecimal("200.00"));
        rule.setActive(true);
        when(validationRuleRepository.findActiveRulesForProduct(1L)).thenReturn(List.of(rule));

        double score = anomalyDetectionService.computeConfidenceScore(entry);

        assertThat(score).isEqualTo(0.2);
    }

    @Test
    void should_detect_duplicate_within_30_minutes() {
        PriceEntryRequest request = new PriceEntryRequest(
                1L, 2L, new BigDecimal("50.00"), "kg", LocalDate.now(), null, null
        );
        when(priceEntryRepository.existsRecentDuplicate(eq(1L), eq(2L), eq(9L), eq(LocalDate.now()), any(Instant.class)))
                .thenReturn(true);

        assertThat(anomalyDetectionService.isDuplicate(request, 9L)).isTrue();
    }

    private PriceEntry buildEntry(BigDecimal price) {
        Product product = new Product();
        product.setId(1L);

        Market market = new Market();
        market.setId(2L);

        PriceEntry entry = new PriceEntry();
        entry.setProduct(product);
        entry.setMarket(market);
        entry.setPrice(price);
        entry.setPriceDate(LocalDate.now());
        return entry;
    }
}
