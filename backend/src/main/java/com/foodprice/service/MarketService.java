// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/MarketService.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Logique métier référentiel marchés
// ============================================================
package com.foodprice.service;

import com.foodprice.config.CacheConfig;
import com.foodprice.dto.market.MarketRequest;
import com.foodprice.dto.market.MarketResponse;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import com.foodprice.entity.enums.MarketType;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.MarketMapper;
import com.foodprice.repository.CityRepository;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.MarketSpecifications;
import com.foodprice.util.HaversineUtils;
import com.foodprice.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MarketService {

    private final MarketRepository marketRepository;
    private final CityRepository cityRepository;
    private final MarketMapper marketMapper;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public Page<MarketResponse> getAllMarkets(Long cityId, String type, Boolean active, Pageable pageable) {
        MarketType marketType = parseMarketType(type);
        Page<Market> page = marketRepository.findAll(
                MarketSpecifications.withFilters(cityId, marketType, active),
                pageable
        );
        return page.map(market -> toResponseWithPriceCount(market));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_MARKETS, key = "#id")
    public MarketResponse getMarketById(Long id) {
        Market market = findMarketWithCityOrThrow(id);
        return toResponseWithPriceCount(market);
    }

    @Transactional(readOnly = true)
    public Page<MarketResponse> getNearbyMarkets(BigDecimal lat, BigDecimal lng, double radiusKm, Pageable pageable) {
        if (!HaversineUtils.hasCoordinates(lat, lng)) {
            throw new IllegalArgumentException("Latitude and longitude are required");
        }

        double latitude = lat.doubleValue();
        double longitude = lng.doubleValue();

        List<MarketResponse> nearby = marketRepository.findAllActiveWithCoordinates().stream()
                .filter(market -> HaversineUtils.hasCoordinates(market.getLat(), market.getLng()))
                .map(market -> {
                    double distance = HaversineUtils.distanceKm(
                            latitude,
                            longitude,
                            market.getLat().doubleValue(),
                            market.getLng().doubleValue()
                    );
                    return new MarketDistance(market, distance);
                })
                .filter(item -> item.distanceKm() <= radiusKm)
                .sorted(Comparator.comparingDouble(MarketDistance::distanceKm))
                .map(item -> toResponseWithPriceCount(item.market()))
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), nearby.size());
        List<MarketResponse> content = start >= nearby.size() ? List.of() : nearby.subList(start, end);
        return new PageImpl<>(content, pageable, nearby.size());
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = CacheConfig.CACHE_MARKETS, allEntries = true)
    public MarketResponse createMarket(MarketRequest request, String ipAddress) {
        City city = cityRepository.findById(request.cityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found: " + request.cityId(), "CITY_NOT_FOUND"));

        Market market = marketMapper.toEntity(request);
        market.setCity(city);
        Market saved = marketRepository.save(market);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "CREATE",
                "markets",
                saved.getId(),
                "{\"name\":\"" + saved.getName() + "\"}",
                ipAddress
        );

        return toResponseWithPriceCount(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = CacheConfig.CACHE_MARKETS, key = "#id")
    public MarketResponse updateMarket(Long id, MarketRequest request, String ipAddress) {
        Market market = findMarketWithCityOrThrow(id);

        if (request.cityId() != null && !request.cityId().equals(market.getCity().getId())) {
            City city = cityRepository.findById(request.cityId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "City not found: " + request.cityId(),
                            "CITY_NOT_FOUND"
                    ));
            market.setCity(city);
        }

        marketMapper.updateEntity(request, market);
        Market saved = marketRepository.save(market);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "UPDATE",
                "markets",
                saved.getId(),
                "{\"name\":\"" + saved.getName() + "\"}",
                ipAddress
        );

        return toResponseWithPriceCount(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = CacheConfig.CACHE_MARKETS, key = "#id")
    public void deactivateMarket(Long id, String ipAddress) {
        Market market = findMarketWithCityOrThrow(id);
        market.setActive(false);
        marketRepository.save(market);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "DEACTIVATE",
                "markets",
                id,
                null,
                ipAddress
        );
    }

    private Market findMarketWithCityOrThrow(Long id) {
        return marketRepository.findByIdWithCity(id)
                .orElseThrow(() -> new ResourceNotFoundException("Market not found: " + id, "MARKET_NOT_FOUND"));
    }

    private MarketResponse toResponseWithPriceCount(Market market) {
        MarketResponse base = marketMapper.toResponse(market);
        long priceCount = marketRepository.countApprovedPricesToday(market.getId(), LocalDate.now());
        return new MarketResponse(
                base.id(),
                base.name(),
                base.city(),
                base.address(),
                base.lat(),
                base.lng(),
                base.marketType(),
                base.schedule(),
                base.isActive(),
                priceCount,
                base.createdAt()
        );
    }

    private MarketType parseMarketType(String type) {
        if (!StringUtils.hasText(type)) {
            return null;
        }
        try {
            return MarketType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid market type: " + type);
        }
    }

    private record MarketDistance(Market market, double distanceKm) {
    }
}
