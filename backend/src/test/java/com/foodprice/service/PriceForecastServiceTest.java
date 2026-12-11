// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/PriceForecastServiceTest.java
// Étape   : P1 – Prévision prix
// Rôle    : Tests FORECAST_INSUFFICIENT_HISTORY + forecast nominal
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.phase2.ForecastPointDto;
import com.foodprice.dto.phase2.PriceForecastResponse;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.enums.MarketType;
import com.foodprice.exception.BusinessException;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.PriceConsultationRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.consultation.PriceHistoryProjection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceForecastServiceTest {

    @Mock
    private PriceConsultationRepository consultationRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private MarketRepository marketRepository;

    @InjectMocks
    private PriceForecastService priceForecastService;

    @Test
    void should_throw_FORECAST_INSUFFICIENT_HISTORY_when_fewer_than_four_points() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(1L)));
        when(marketRepository.findById(2L)).thenReturn(Optional.of(market(2L)));
        when(consultationRepository.findPriceHistory(eq(1L), eq(2L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(historyPoints(3));

        assertThatThrownBy(() -> priceForecastService.forecast(1L, 2L, 14))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    BusinessException be = (BusinessException) ex;
                    assertThat(be.getCode()).isEqualTo("FORECAST_INSUFFICIENT_HISTORY");
                    assertThat(be.getMessage()).contains("at least 4");
                });
    }

    @Test
    void should_return_linear_forecast_when_history_is_sufficient() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(1L)));
        when(marketRepository.findById(2L)).thenReturn(Optional.of(market(2L)));
        when(consultationRepository.findPriceHistory(eq(1L), eq(2L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(historyPoints(6));

        PriceForecastResponse response = priceForecastService.forecast(1L, 2L, 7);

        assertThat(response.horizonDays()).isEqualTo(7);
        assertThat(response.method()).isEqualTo("LINEAR_REGRESSION");
        assertThat(response.currentAvgPrice()).isNotNull();
        assertThat(response.forecastPrice()).isNotNull();
        assertThat(response.points()).isNotEmpty();
        assertThat(response.points().stream().anyMatch(ForecastPointDto::forecast)).isTrue();
    }

    private static Product product(Long id) {
        Product product = new Product();
        product.setId(id);
        product.setName("Riz");
        product.setNamePt("Arroz");
        product.setCategory("Céréales");
        product.setCategoryPt("Cereais");
        product.setDefaultUnit("kg");
        return product;
    }

    private static Market market(Long id) {
        City city = new City();
        city.setId(1L);
        city.setName("Bissau");

        Market market = new Market();
        market.setId(id);
        market.setName("Bandim");
        market.setMarketType(MarketType.DAILY);
        market.setCity(city);
        return market;
    }

    private static List<PriceHistoryProjection> historyPoints(int count) {
        LocalDate start = LocalDate.now().minusDays(count);
        return IntStream.range(0, count)
                .mapToObj(i -> (PriceHistoryProjection) new FixedHistory(
                        start.plusDays(i),
                        BigDecimal.valueOf(100 + i)
                ))
                .toList();
    }

    private record FixedHistory(LocalDate priceDate, BigDecimal avgPrice) implements PriceHistoryProjection {
        @Override
        public LocalDate getPriceDate() {
            return priceDate;
        }

        @Override
        public BigDecimal getAvgPrice() {
            return avgPrice;
        }

        @Override
        public BigDecimal getMinPrice() {
            return avgPrice;
        }

        @Override
        public BigDecimal getMaxPrice() {
            return avgPrice;
        }

        @Override
        public Long getEntryCount() {
            return 1L;
        }
    }
}
