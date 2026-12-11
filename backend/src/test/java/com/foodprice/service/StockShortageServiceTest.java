// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/StockShortageServiceTest.java
// Étape   : P0 – Shortages confirm
// Rôle    : Tests unitaires confirm / dismiss + audit
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.StockShortageReport;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.exception.UnprocessableValidationException;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.StockShortageRepository;
import com.foodprice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockShortageServiceTest {

    @Mock
    private StockShortageRepository shortageRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private MarketRepository marketRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private StockShortageService stockShortageService;

    @Test
    void should_confirm_reported_shortage_and_audit() {
        StockShortageReport report = reportedShortage(10L);
        User reviewer = reviewer(99L);
        when(shortageRepository.findById(10L)).thenReturn(Optional.of(report));
        when(userRepository.findById(99L)).thenReturn(Optional.of(reviewer));
        when(shortageRepository.save(any(StockShortageReport.class))).thenAnswer(inv -> inv.getArgument(0));

        StockShortageResponse response = stockShortageService.confirm(10L, 99L, "127.0.0.1");

        assertThat(response.status()).isEqualTo(ShortageStatus.CONFIRMED);
        assertThat(report.getReviewedBy()).isEqualTo(reviewer);
        assertThat(report.getReviewedAt()).isNotNull();
        verify(auditLogService).log(
                eq(99L),
                eq("STOCK_SHORTAGE_CONFIRMED"),
                eq("stock_shortage_reports"),
                eq(10L),
                eq("{\"status\":\"CONFIRMED\"}"),
                eq("127.0.0.1")
        );
    }

    @Test
    void should_dismiss_reported_shortage_and_audit() {
        StockShortageReport report = reportedShortage(11L);
        User reviewer = reviewer(99L);
        when(shortageRepository.findById(11L)).thenReturn(Optional.of(report));
        when(userRepository.findById(99L)).thenReturn(Optional.of(reviewer));
        when(shortageRepository.save(any(StockShortageReport.class))).thenAnswer(inv -> inv.getArgument(0));

        StockShortageResponse response = stockShortageService.dismiss(11L, 99L, "10.0.0.1");

        assertThat(response.status()).isEqualTo(ShortageStatus.DISMISSED);
        verify(auditLogService).log(
                eq(99L),
                eq("STOCK_SHORTAGE_DISMISSED"),
                eq("stock_shortage_reports"),
                eq(11L),
                eq("{\"status\":\"DISMISSED\"}"),
                eq("10.0.0.1")
        );
    }

    @Test
    void should_reject_confirm_when_already_reviewed() {
        StockShortageReport report = reportedShortage(12L);
        report.setStatus(ShortageStatus.CONFIRMED);
        when(shortageRepository.findById(12L)).thenReturn(Optional.of(report));

        assertThatThrownBy(() -> stockShortageService.confirm(12L, 99L, "127.0.0.1"))
                .isInstanceOf(UnprocessableValidationException.class)
                .extracting(ex -> ((UnprocessableValidationException) ex).getCode())
                .isEqualTo("STOCK_SHORTAGE_ALREADY_REVIEWED");
    }

    @Test
    void should_reject_dismiss_without_reviewer() {
        StockShortageReport report = reportedShortage(13L);
        when(shortageRepository.findById(13L)).thenReturn(Optional.of(report));

        assertThatThrownBy(() -> stockShortageService.dismiss(13L, null, null))
                .isInstanceOf(UnprocessableValidationException.class)
                .extracting(ex -> ((UnprocessableValidationException) ex).getCode())
                .isEqualTo("REVIEWER_REQUIRED");
    }

    private static StockShortageReport reportedShortage(Long id) {
        City city = new City();
        city.setId(1L);
        city.setName("Conakry");

        Market market = new Market();
        market.setId(2L);
        market.setName("Madina");
        market.setCity(city);

        Product product = new Product();
        product.setId(3L);
        product.setName("Riz");

        StockShortageReport report = new StockShortageReport();
        report.setId(id);
        report.setMarket(market);
        report.setProduct(product);
        report.setStatus(ShortageStatus.REPORTED);
        report.setReportedAt(Instant.parse("2026-03-01T10:00:00Z"));
        report.setComment("Rupture");
        return report;
    }

    private static User reviewer(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }
}
