// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/PriceConsultationService.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Consultation publique des prix, comparaison et historique
// ============================================================
package com.foodprice.service;

import com.foodprice.config.CacheConfig;
import com.foodprice.dto.price.BasketCompareRequest;
import com.foodprice.dto.price.BasketComparisonResponse;
import com.foodprice.dto.price.BasketItemPriceDto;
import com.foodprice.dto.price.BasketItemRequest;
import com.foodprice.dto.price.CityRefDto;
import com.foodprice.dto.price.MarketBasketDto;
import com.foodprice.dto.price.MarketPriceDto;
import com.foodprice.dto.price.MarketPriceSheetResponse;
import com.foodprice.dto.price.MarketRefDto;
import com.foodprice.dto.price.MarketSheetProductDto;
import com.foodprice.dto.price.PriceComparisonResponse;
import com.foodprice.dto.price.PriceHistoryPointDto;
import com.foodprice.dto.price.PriceHistoryResponse;
import com.foodprice.dto.price.ProductRefDto;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.enums.PriceTrend;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.repository.CityRepository;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.PriceConsultationRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.consultation.BasketMarketPriceProjection;
import com.foodprice.repository.consultation.MarketPriceTodayProjection;
import com.foodprice.repository.consultation.MarketProductPriceProjection;
import com.foodprice.repository.consultation.PriceHistoryProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PriceConsultationService {

    private static final BigDecimal TREND_THRESHOLD_PCT = new BigDecimal("3.00");

    private final PriceConsultationRepository consultationRepository;
    private final ProductRepository productRepository;
    private final MarketRepository marketRepository;
    private final CityRepository cityRepository;
    private final PriceConsultationMapper consultationMapper;

    @Transactional(readOnly = true)
    @Cacheable(
            value = CacheConfig.CACHE_PRICES_TODAY,
            key = "#productId + '-' + #cityId + '-' + T(java.time.LocalDate).now()"
    )
    public List<MarketPriceDto> getPricesToday(Long productId, Long cityId) {
        ensureProductExists(productId);
        if (cityId != null) {
            ensureCityExists(cityId);
        }

        LocalDate today = LocalDate.now();
        return consultationRepository.findPricesToday(productId, cityId, today).stream()
                .map(row -> consultationMapper.toMarketPriceDto(row, null, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public PriceComparisonResponse comparePrices(
            Long productId,
            Long cityId,
            Double userLat,
            Double userLng
    ) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId, "PRODUCT_NOT_FOUND"));

        City city = null;
        if (cityId != null) {
            city = cityRepository.findById(cityId)
                    .orElseThrow(() -> new ResourceNotFoundException("City not found: " + cityId, "CITY_NOT_FOUND"));
        }

        LocalDate today = LocalDate.now();
        List<MarketPriceDto> markets = consultationRepository.findPricesToday(productId, cityId, today).stream()
                .map(row -> consultationMapper.toMarketPriceDto(row, userLat, userLng))
                .toList();

        if (markets.isEmpty()) {
            return new PriceComparisonResponse(
                    consultationMapper.toProductRef(
                        product.getId(),
                        product.getName(),
                        product.getNamePt(),
                        product.getCategory(),
                        product.getCategoryPt(),
                        product.getDefaultUnit()),
                    city != null ? new CityRefDto(city.getId(), city.getName()) : null,
                    today,
                    List.of(),
                    null,
                    null,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }

        MarketPriceDto cheapest = markets.getFirst();
        MarketPriceDto mostExpensive = markets.getLast();

        BigDecimal average = markets.stream()
                .map(MarketPriceDto::avgPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(markets.size()), 2, RoundingMode.HALF_UP);

        BigDecimal savingsAmount = average.subtract(cheapest.avgPrice()).max(BigDecimal.ZERO);
        BigDecimal savingsPct = average.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : savingsAmount.multiply(BigDecimal.valueOf(100))
                .divide(average, 2, RoundingMode.HALF_UP);

        return new PriceComparisonResponse(
                consultationMapper.toProductRef(
                        product.getId(),
                        product.getName(),
                        product.getNamePt(),
                        product.getCategory(),
                        product.getCategoryPt(),
                        product.getDefaultUnit()),
                city != null ? new CityRefDto(city.getId(), city.getName()) : null,
                today,
                markets,
                cheapest,
                mostExpensive,
                savingsAmount,
                savingsPct
        );
    }

    @Transactional(readOnly = true)
    public PriceHistoryResponse getPriceHistory(Long productId, Long marketId, int days) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId, "PRODUCT_NOT_FOUND"));
        Market market = marketRepository.findById(marketId)
                .orElseThrow(() -> new ResourceNotFoundException("Market not found: " + marketId, "MARKET_NOT_FOUND"));

        int periodDays = Math.max(days, 1);
        LocalDate toDate = LocalDate.now();
        LocalDate fromDate = toDate.minusDays(periodDays - 1L);

        List<PriceHistoryPointDto> points = consultationRepository
                .findPriceHistory(productId, marketId, fromDate, toDate).stream()
                .map(consultationMapper::toHistoryPoint)
                .toList();

        if (points.isEmpty()) {
            return new PriceHistoryResponse(
                    consultationMapper.toProductRef(
                        product.getId(),
                        product.getName(),
                        product.getNamePt(),
                        product.getCategory(),
                        product.getCategoryPt(),
                        product.getDefaultUnit()),
                    toMarketRef(market),
                    points,
                    PriceTrend.STABLE,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    periodDays
            );
        }

        BigDecimal periodAvg = average(points.stream().map(PriceHistoryPointDto::avgPrice).toList());
        BigDecimal periodMin = points.stream().map(PriceHistoryPointDto::minPrice).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal periodMax = points.stream().map(PriceHistoryPointDto::maxPrice).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

        BigDecimal first = points.getFirst().avgPrice();
        BigDecimal last = points.getLast().avgPrice();
        BigDecimal variationPct = first.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : last.subtract(first)
                .multiply(BigDecimal.valueOf(100))
                .divide(first, 2, RoundingMode.HALF_UP);

        PriceTrend trend = resolveTrend(variationPct);

        return new PriceHistoryResponse(
                consultationMapper.toProductRef(
                        product.getId(),
                        product.getName(),
                        product.getNamePt(),
                        product.getCategory(),
                        product.getCategoryPt(),
                        product.getDefaultUnit()),
                toMarketRef(market),
                points,
                trend,
                variationPct,
                periodAvg,
                periodMin,
                periodMax,
                periodDays
        );
    }

    @Transactional(readOnly = true)
    public MarketPriceSheetResponse getMarketPriceSheet(Long marketId) {
        Market market = marketRepository.findByIdWithCity(marketId)
                .orElseThrow(() -> new ResourceNotFoundException("Market not found: " + marketId, "MARKET_NOT_FOUND"));

        LocalDate today = LocalDate.now();
        List<MarketSheetProductDto> products = consultationRepository
                .findProductsWithLatestPrices(marketId, today).stream()
                .map(this::toSheetProduct)
                .toList();

        return new MarketPriceSheetResponse(toMarketRef(market), today, products);
    }

    @Transactional(readOnly = true)
    public BasketComparisonResponse getBasketComparison(BasketCompareRequest request) {
        ensureCityExists(request.cityId());

        LocalDate today = LocalDate.now();
        List<Long> productIds = request.items().stream()
                .map(BasketItemRequest::productId)
                .distinct()
                .toList();

        Map<Long, BasketItemRequest> itemByProduct = request.items().stream()
                .collect(Collectors.toMap(
                        BasketItemRequest::productId,
                        item -> item,
                        (left, right) -> left,
                        LinkedHashMap::new
                ));

        List<BasketMarketPriceProjection> priceRows = consultationRepository
                .findBasketPricesForCity(productIds, request.cityId(), today);

        Map<Long, List<BasketMarketPriceProjection>> rowsByMarket = priceRows.stream()
                .collect(Collectors.groupingBy(BasketMarketPriceProjection::getMarketId, LinkedHashMap::new, Collectors.toList()));

        List<MarketBasketDto> marketBaskets = new ArrayList<>();
        Set<Long> globallyAvailableProducts = new HashSet<>();

        for (List<BasketMarketPriceProjection> marketRows : rowsByMarket.values()) {
            BasketMarketPriceProjection first = marketRows.getFirst();
            Map<Long, BasketMarketPriceProjection> priceByProduct = marketRows.stream()
                    .collect(Collectors.toMap(BasketMarketPriceProjection::getProductId, row -> row));

            List<BasketItemPriceDto> lineItems = new ArrayList<>();
            BigDecimal totalCost = BigDecimal.ZERO;
            int missingCount = 0;

            for (BasketItemRequest item : request.items()) {
                BasketMarketPriceProjection row = priceByProduct.get(item.productId());
                if (row == null) {
                    lineItems.add(new BasketItemPriceDto(
                            item.productId(),
                            resolveProductName(item.productId()),
                            item.quantity(),
                            item.unit(),
                            null,
                            null,
                            false
                    ));
                    missingCount++;
                    continue;
                }

                globallyAvailableProducts.add(item.productId());
                BigDecimal lineTotal = row.getAvgPrice().multiply(item.quantity()).setScale(2, RoundingMode.HALF_UP);
                totalCost = totalCost.add(lineTotal);
                lineItems.add(new BasketItemPriceDto(
                        item.productId(),
                        row.getProductName(),
                        item.quantity(),
                        row.getUnit(),
                        row.getAvgPrice(),
                        lineTotal,
                        true
                ));
            }

            MarketRefDto marketRef = new MarketRefDto(
                    first.getMarketId(),
                    first.getMarketName(),
                    first.getMarketType(),
                    first.getCityName()
            );
            marketBaskets.add(new MarketBasketDto(marketRef, totalCost, lineItems, missingCount));
        }

        marketBaskets.sort(Comparator.comparing(MarketBasketDto::totalCost));

        List<ProductRefDto> missingProducts = request.items().stream()
                .map(BasketItemRequest::productId)
                .filter(productId -> !globallyAvailableProducts.contains(productId))
                .distinct()
                .map(productId -> productRepository.findById(productId)
                        .map(product -> consultationMapper.toProductRef(
                                product.getId(),
                                product.getName(),
                                product.getNamePt(),
                                product.getCategory(),
                                product.getCategoryPt(),
                                product.getDefaultUnit()
                        ))
                        .orElse(consultationMapper.toProductRef(
                                productId, "Produit #" + productId, null, null, null, null)))
                .toList();

        return new BasketComparisonResponse(request.cityId(), today, marketBaskets, missingProducts);
    }

    private MarketSheetProductDto toSheetProduct(MarketProductPriceProjection row) {
        ProductRefDto product = consultationMapper.toProductRef(
                row.getProductId(),
                row.getProductName(),
                row.getProductNamePt(),
                row.getCategory(),
                row.getCategoryPt(),
                row.getDefaultUnit()
        );
        return new MarketSheetProductDto(
                product,
                row.getMinPrice(),
                row.getMaxPrice(),
                row.getAvgPrice(),
                row.getUnit(),
                row.getEntryCount() != null ? row.getEntryCount() : 0L,
                row.getConfidenceScore()
        );
    }

    private MarketRefDto toMarketRef(Market market) {
        String cityName = market.getCity() != null ? market.getCity().getName() : null;
        return new MarketRefDto(
                market.getId(),
                market.getName(),
                market.getMarketType() != null ? market.getMarketType().name() : null,
                cityName
        );
    }

    private PriceTrend resolveTrend(BigDecimal variationPct) {
        if (variationPct.compareTo(TREND_THRESHOLD_PCT) > 0) {
            return PriceTrend.HAUSSE;
        }
        if (variationPct.compareTo(TREND_THRESHOLD_PCT.negate()) < 0) {
            return PriceTrend.BAISSE;
        }
        return PriceTrend.STABLE;
    }

    private BigDecimal average(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return values.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }

    private void ensureProductExists(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found: " + productId, "PRODUCT_NOT_FOUND");
        }
    }

    private void ensureCityExists(Long cityId) {
        if (!cityRepository.existsById(cityId)) {
            throw new ResourceNotFoundException("City not found: " + cityId, "CITY_NOT_FOUND");
        }
    }

    private String resolveProductName(Long productId) {
        return productRepository.findById(productId)
                .map(Product::getName)
                .orElse("Produit #" + productId);
    }
}
