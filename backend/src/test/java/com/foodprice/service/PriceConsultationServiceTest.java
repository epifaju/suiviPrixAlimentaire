// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/PriceConsultationServiceTest.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Tests unitaires PriceConsultationService
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.BasketCompareRequest;
import com.foodprice.dto.price.BasketComparisonResponse;
import com.foodprice.dto.price.BasketItemRequest;
import com.foodprice.dto.price.MarketBasketDto;
import com.foodprice.dto.price.MarketPriceDto;
import com.foodprice.dto.price.PriceComparisonResponse;
import com.foodprice.dto.price.PriceHistoryResponse;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.enums.MarketType;
import com.foodprice.entity.enums.PriceTrend;
import com.foodprice.repository.CityRepository;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.PriceConsultationRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.consultation.BasketMarketPriceProjection;
import com.foodprice.repository.consultation.MarketPriceTodayProjection;
import com.foodprice.repository.consultation.PriceHistoryProjection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PriceConsultationServiceTest {

    @Mock
    private PriceConsultationRepository consultationRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private MarketRepository marketRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private PriceConsultationMapper consultationMapper;

    @InjectMocks
    private PriceConsultationService priceConsultationService;

    @Test
    void should_return_prices_today_sorted_by_avg_price_asc() {
        MarketPriceTodayProjection cheap = mockMarketRow(1L, "Marché A", "70.00", "75.00", "72.00");
        MarketPriceTodayProjection expensive = mockMarketRow(2L, "Marché B", "90.00", "95.00", "92.00");
        when(productRepository.existsById(1L)).thenReturn(true);
        when(cityRepository.existsById(1L)).thenReturn(true);
        when(consultationRepository.findPricesToday(eq(1L), eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(cheap, expensive));
        when(consultationMapper.toMarketPriceDto(cheap, null, null))
                .thenReturn(marketDto(1L, "Marché A", "72.00"));
        when(consultationMapper.toMarketPriceDto(expensive, null, null))
                .thenReturn(marketDto(2L, "Marché B", "92.00"));

        List<MarketPriceDto> result = priceConsultationService.getPricesToday(1L, 1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).avgPrice()).isLessThan(result.get(1).avgPrice());
    }

    @Test
    void should_compute_distance_km_when_gps_coordinates_provided() {
        Product product = buildProduct();
        City city = buildCity();
        MarketPriceTodayProjection row = mockMarketRow(1L, "Marché A", "80.00", "85.00", "82.50");
        MarketPriceDto withDistance = new MarketPriceDto(
                1L, "Marché A", "DAILY", "Maputo",
                new BigDecimal("80.00"), new BigDecimal("85.00"), new BigDecimal("82.50"),
                "kg", 2L, new BigDecimal("0.95"), LocalDate.now(),
                new BigDecimal("-25.96"), new BigDecimal("32.58"), 1.2
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cityRepository.findById(1L)).thenReturn(Optional.of(city));
        when(consultationRepository.findPricesToday(eq(1L), eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(row));
        when(consultationMapper.toProductRef(1L, "Riz", "Arroz", "Céréales", "Cereais", "kg"))
                .thenReturn(new com.foodprice.dto.price.ProductRefDto(1L, "Riz", "Arroz", "Céréales", "Cereais", "kg"));
        when(consultationMapper.toMarketPriceDto(row, -25.96, 32.58)).thenReturn(withDistance);

        PriceComparisonResponse response = priceConsultationService.comparePrices(1L, 1L, -25.96, 32.58);

        verify(consultationMapper).toMarketPriceDto(row, -25.96, 32.58);
        assertThat(response.markets().getFirst().distanceKm()).isEqualTo(1.2);
    }

    @Test
    void should_return_prices_today_for_product_and_city() {
        MarketPriceTodayProjection row = mockMarketRow(1L, "Marché A", "80.00", "85.00", "82.50");
        MarketPriceDto dto = new MarketPriceDto(
                1L, "Marché A", "DAILY", "Maputo",
                new BigDecimal("80.00"), new BigDecimal("85.00"), new BigDecimal("82.50"),
                "kg", 2L, new BigDecimal("0.95"), LocalDate.now(),
                new BigDecimal("-25.96"), new BigDecimal("32.58"), null
        );

        when(productRepository.existsById(1L)).thenReturn(true);
        when(cityRepository.existsById(1L)).thenReturn(true);
        when(consultationRepository.findPricesToday(eq(1L), eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(row));
        when(consultationMapper.toMarketPriceDto(row, null, null)).thenReturn(dto);

        List<MarketPriceDto> result = priceConsultationService.getPricesToday(1L, 1L);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().marketName()).isEqualTo("Marché A");
        assertThat(result.getFirst().avgPrice()).isEqualByComparingTo("82.50");
    }

    @Test
    void should_compare_three_markets_and_compute_savings() {
        Product product = buildProduct();
        City city = buildCity();

        List<MarketPriceTodayProjection> rows = List.of(
                mockMarketRow(1L, "Marché A", "78.00", "80.00", "79.00"),
                mockMarketRow(2L, "Marché B", "82.00", "86.00", "84.00"),
                mockMarketRow(3L, "Marché C", "90.00", "95.00", "92.50")
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cityRepository.findById(1L)).thenReturn(Optional.of(city));
        when(consultationRepository.findPricesToday(eq(1L), eq(1L), any(LocalDate.class))).thenReturn(rows);
        when(consultationMapper.toProductRef(1L, "Riz", "Arroz", "Céréales", "Cereais", "kg"))
                .thenReturn(new com.foodprice.dto.price.ProductRefDto(1L, "Riz", "Arroz", "Céréales", "Cereais", "kg"));

        when(consultationMapper.toMarketPriceDto(any(), eq(null), eq(null)))
                .thenAnswer(invocation -> {
                    MarketPriceTodayProjection projection = invocation.getArgument(0);
                    return new MarketPriceDto(
                            projection.getMarketId(),
                            projection.getMarketName(),
                            projection.getMarketType(),
                            projection.getCityName(),
                            projection.getMinPrice(),
                            projection.getMaxPrice(),
                            projection.getAvgPrice(),
                            projection.getUnit(),
                            projection.getEntryCount(),
                            projection.getConfidenceScore(),
                            projection.getPriceDate(),
                            projection.getLat(),
                            projection.getLng(),
                            null
                    );
                });

        PriceComparisonResponse response = priceConsultationService.comparePrices(1L, 1L, null, null);

        assertThat(response.markets()).hasSize(3);
        assertThat(response.cheapestMarket().marketName()).isEqualTo("Marché A");
        assertThat(response.mostExpensive().marketName()).isEqualTo("Marché C");
        assertThat(response.savingsAmount()).isGreaterThan(BigDecimal.ZERO);
        assertThat(response.savingsPct()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    void should_detect_hausse_trend_on_price_history() {
        Product product = buildProduct();
        Market market = buildMarket();

        PriceHistoryProjection day1 = mockHistoryRow(LocalDate.now().minusDays(2), "100.00");
        PriceHistoryProjection day2 = mockHistoryRow(LocalDate.now().minusDays(1), "105.00");
        PriceHistoryProjection day3 = mockHistoryRow(LocalDate.now(), "112.00");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(marketRepository.findById(2L)).thenReturn(Optional.of(market));
        when(consultationRepository.findPriceHistory(eq(1L), eq(2L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(day1, day2, day3));
        when(consultationMapper.toProductRef(1L, "Riz", "Arroz", "Céréales", "Cereais", "kg"))
                .thenReturn(new com.foodprice.dto.price.ProductRefDto(1L, "Riz", "Arroz", "Céréales", "Cereais", "kg"));
        when(consultationMapper.toHistoryPoint(any()))
                .thenAnswer(invocation -> {
                    PriceHistoryProjection projection = invocation.getArgument(0);
                    return new com.foodprice.dto.price.PriceHistoryPointDto(
                            projection.getPriceDate(),
                            projection.getAvgPrice(),
                            projection.getMinPrice(),
                            projection.getMaxPrice(),
                            projection.getEntryCount()
                    );
                });

        PriceHistoryResponse response = priceConsultationService.getPriceHistory(1L, 2L, 3);

        assertThat(response.trend()).isEqualTo(PriceTrend.HAUSSE);
        assertThat(response.variationPct()).isGreaterThan(new BigDecimal("3.00"));
        assertThat(response.points()).hasSize(3);
    }

    @Test
    void should_compare_basket_with_three_products() {
        when(cityRepository.existsById(1L)).thenReturn(true);
        when(productRepository.findById(3L)).thenReturn(Optional.of(buildProduct(3L, "Oignon")));

        List<BasketMarketPriceProjection> basketRows = List.of(
                mockBasketRow(10L, "Marché A", 1L, "Riz", "80.00"),
                mockBasketRow(10L, "Marché A", 2L, "Tomate", "40.00"),
                mockBasketRow(10L, "Marché A", 3L, "Oignon", "35.00"),
                mockBasketRow(11L, "Marché B", 1L, "Riz", "85.00"),
                mockBasketRow(11L, "Marché B", 2L, "Tomate", "42.00")
        );
        when(consultationRepository.findBasketPricesForCity(any(), eq(1L), any(LocalDate.class)))
                .thenReturn(basketRows);

        BasketCompareRequest request = new BasketCompareRequest(
                1L,
                List.of(
                        new BasketItemRequest(1L, BigDecimal.ONE, "kg"),
                        new BasketItemRequest(2L, BigDecimal.ONE, "kg"),
                        new BasketItemRequest(3L, BigDecimal.ONE, "kg")
                )
        );

        BasketComparisonResponse response = priceConsultationService.getBasketComparison(request);

        assertThat(response.markets()).hasSize(2);
        assertThat(response.markets().getFirst().market().name()).isEqualTo("Marché B");
        assertThat(response.markets().getFirst().missingCount()).isEqualTo(1);

        MarketBasketDto fullBasketMarket = response.markets().stream()
                .filter(market -> market.missingCount() == 0)
                .findFirst()
                .orElseThrow();
        assertThat(fullBasketMarket.market().name()).isEqualTo("Marché A");
        assertThat(fullBasketMarket.totalCost()).isEqualByComparingTo("155.00");

        assertThat(response.missingProducts()).isEmpty();
    }

    private Product buildProduct() {
        return buildProduct(1L, "Riz");
    }

    private Product buildProduct(Long id, String name) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setCategory("Céréales");
        product.setDefaultUnit("kg");
        return product;
    }

    private City buildCity() {
        City city = new City();
        city.setId(1L);
        city.setName("Maputo");
        return city;
    }

    private Market buildMarket() {
        Market market = new Market();
        market.setId(2L);
        market.setName("Marché Central");
        market.setMarketType(MarketType.DAILY);
        market.setCity(buildCity());
        return market;
    }

    private MarketPriceDto marketDto(Long id, String name, String avg) {
        return new MarketPriceDto(
                id, name, "DAILY", "Maputo",
                new BigDecimal(avg), new BigDecimal(avg), new BigDecimal(avg),
                "kg", 1L, new BigDecimal("0.90"), LocalDate.now(),
                null, null, null
        );
    }

    private MarketPriceTodayProjection mockMarketRow(
            Long marketId,
            String name,
            String min,
            String max,
            String avg
    ) {
        MarketPriceTodayProjection projection = mock(MarketPriceTodayProjection.class);
        when(projection.getMarketId()).thenReturn(marketId);
        when(projection.getMarketName()).thenReturn(name);
        when(projection.getMarketType()).thenReturn("DAILY");
        when(projection.getCityName()).thenReturn("Maputo");
        when(projection.getMinPrice()).thenReturn(new BigDecimal(min));
        when(projection.getMaxPrice()).thenReturn(new BigDecimal(max));
        when(projection.getAvgPrice()).thenReturn(new BigDecimal(avg));
        when(projection.getUnit()).thenReturn("kg");
        when(projection.getEntryCount()).thenReturn(1L);
        when(projection.getConfidenceScore()).thenReturn(new BigDecimal("0.90"));
        when(projection.getPriceDate()).thenReturn(LocalDate.now());
        when(projection.getLat()).thenReturn(new BigDecimal("-25.96"));
        when(projection.getLng()).thenReturn(new BigDecimal("32.58"));
        return projection;
    }

    private PriceHistoryProjection mockHistoryRow(LocalDate date, String avg) {
        PriceHistoryProjection projection = mock(PriceHistoryProjection.class);
        when(projection.getPriceDate()).thenReturn(date);
        when(projection.getAvgPrice()).thenReturn(new BigDecimal(avg));
        when(projection.getMinPrice()).thenReturn(new BigDecimal(avg));
        when(projection.getMaxPrice()).thenReturn(new BigDecimal(avg));
        when(projection.getEntryCount()).thenReturn(1L);
        return projection;
    }

    private BasketMarketPriceProjection mockBasketRow(
            Long marketId,
            String marketName,
            Long productId,
            String productName,
            String avg
    ) {
        BasketMarketPriceProjection projection = mock(BasketMarketPriceProjection.class);
        when(projection.getMarketId()).thenReturn(marketId);
        when(projection.getMarketName()).thenReturn(marketName);
        when(projection.getMarketType()).thenReturn("DAILY");
        when(projection.getCityName()).thenReturn("Maputo");
        when(projection.getProductId()).thenReturn(productId);
        when(projection.getProductName()).thenReturn(productName);
        when(projection.getAvgPrice()).thenReturn(new BigDecimal(avg));
        when(projection.getUnit()).thenReturn("kg");
        when(projection.getLat()).thenReturn(null);
        when(projection.getLng()).thenReturn(null);
        return projection;
    }
}
