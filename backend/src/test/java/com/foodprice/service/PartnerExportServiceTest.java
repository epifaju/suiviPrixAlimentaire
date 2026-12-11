// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/PartnerExportServiceTest.java
// Étape   : P1 – Export partenaire
// Rôle    : Tests unitaires basiques PartnerExportService
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.phase2.PartnerPriceRowDto;
import com.foodprice.dto.price.MarketPriceDto;
import com.foodprice.entity.Product;
import com.foodprice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PartnerExportServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PriceConsultationService priceConsultationService;

    @InjectMocks
    private PartnerExportService partnerExportService;

    @Test
    void should_return_empty_list_when_no_products_have_prices_today() {
        when(productRepository.findAllActiveWithPricesToday(LocalDate.now())).thenReturn(List.of());

        List<PartnerPriceRowDto> rows = partnerExportService.exportTodayPrices(1L);

        assertThat(rows).isEmpty();
    }

    @Test
    void should_map_today_prices_to_partner_rows() {
        Product product = new Product();
        product.setId(3L);
        product.setName("Huile");
        when(productRepository.findAllActiveWithPricesToday(LocalDate.now())).thenReturn(List.of(product));

        MarketPriceDto marketPrice = new MarketPriceDto(
                10L,
                "Bandim",
                "DAILY",
                "Bissau",
                new BigDecimal("100"),
                new BigDecimal("120"),
                new BigDecimal("110"),
                "L",
                2L,
                new BigDecimal("0.88"),
                LocalDate.now(),
                null,
                null,
                null
        );
        when(priceConsultationService.getPricesToday(eq(3L), eq(5L))).thenReturn(List.of(marketPrice));

        List<PartnerPriceRowDto> rows = partnerExportService.exportTodayPrices(5L);

        assertThat(rows).hasSize(1);
        PartnerPriceRowDto row = rows.getFirst();
        assertThat(row.productId()).isEqualTo(3L);
        assertThat(row.productName()).isEqualTo("Huile");
        assertThat(row.marketId()).isEqualTo(10L);
        assertThat(row.marketName()).isEqualTo("Bandim");
        assertThat(row.cityName()).isEqualTo("Bissau");
        assertThat(row.avgPrice()).isEqualByComparingTo("110");
        assertThat(row.unit()).isEqualTo("L");
        assertThat(row.confidenceScore()).isEqualByComparingTo("0.88");
    }
}
