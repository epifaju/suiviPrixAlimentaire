// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/StockShortageQueryServiceTest.java
// Étape   : P1 – Stock shortages pagination
// Rôle    : Vérifie que list() retourne un PageResponse
// ============================================================
package com.foodprice.service;

import com.foodprice.common.PageResponse;
import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.StockShortageReport;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.repository.StockShortageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockShortageQueryServiceTest {

    @Mock
    private StockShortageRepository shortageRepository;

    @InjectMocks
    private StockShortageQueryService stockShortageQueryService;

    @Test
    void should_return_PageResponse_when_listing_shortages() {
        Pageable pageable = PageRequest.of(0, 20);
        StockShortageReport report = reportedShortage(15L);

        when(shortageRepository.findFiltered(
                isNull(), isNull(), eq(ShortageStatus.REPORTED), eq(pageable)
        )).thenReturn(new PageImpl<>(List.of(report), pageable, 1));

        PageResponse<StockShortageResponse> page = stockShortageQueryService.list(
                null, null, null, pageable
        );

        assertThat(page.content()).hasSize(1);
        assertThat(page.page()).isEqualTo(0);
        assertThat(page.size()).isEqualTo(20);
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.totalPages()).isEqualTo(1);
        assertThat(page.content().getFirst().id()).isEqualTo(15L);
        assertThat(page.content().getFirst().status()).isEqualTo(ShortageStatus.REPORTED);
        assertThat(page.content().getFirst().productName()).isEqualTo("Riz");
        assertThat(page.content().getFirst().marketName()).isEqualTo("Madina");
        assertThat(page.content().getFirst().cityName()).isEqualTo("Conakry");
    }

    @Test
    void should_pass_explicit_status_filter_to_repository() {
        Pageable pageable = PageRequest.of(1, 10);
        when(shortageRepository.findFiltered(
                eq(2L), eq(1L), eq(ShortageStatus.CONFIRMED), eq(pageable)
        )).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        PageResponse<StockShortageResponse> page = stockShortageQueryService.list(
                2L, 1L, ShortageStatus.CONFIRMED, pageable
        );

        assertThat(page.content()).isEmpty();
        assertThat(page.page()).isEqualTo(1);
        assertThat(page.size()).isEqualTo(10);
        assertThat(page.total()).isZero();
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
}
