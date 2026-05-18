// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/PriceConsultationMapper.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Mapping projections natives → DTOs consultation
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.MarketPriceDto;
import com.foodprice.dto.price.PriceHistoryPointDto;
import com.foodprice.dto.price.ProductRefDto;
import com.foodprice.repository.consultation.MarketPriceTodayProjection;
import com.foodprice.repository.consultation.PriceHistoryProjection;
import com.foodprice.util.HaversineUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PriceConsultationMapper {

    public MarketPriceDto toMarketPriceDto(MarketPriceTodayProjection projection, Double userLat, Double userLng) {
        Double distanceKm = null;
        if (userLat != null && userLng != null
                && HaversineUtils.hasCoordinates(projection.getLat(), projection.getLng())) {
            distanceKm = HaversineUtils.distanceKm(
                    userLat,
                    userLng,
                    projection.getLat().doubleValue(),
                    projection.getLng().doubleValue()
            );
        }

        return new MarketPriceDto(
                projection.getMarketId(),
                projection.getMarketName(),
                projection.getMarketType(),
                projection.getCityName(),
                projection.getMinPrice(),
                projection.getMaxPrice(),
                projection.getAvgPrice(),
                projection.getUnit(),
                projection.getEntryCount() != null ? projection.getEntryCount() : 0L,
                projection.getConfidenceScore(),
                projection.getPriceDate(),
                projection.getLat(),
                projection.getLng(),
                distanceKm
        );
    }

    public PriceHistoryPointDto toHistoryPoint(PriceHistoryProjection projection) {
        return new PriceHistoryPointDto(
                projection.getPriceDate(),
                projection.getAvgPrice(),
                projection.getMinPrice(),
                projection.getMaxPrice(),
                projection.getEntryCount() != null ? projection.getEntryCount() : 0L
        );
    }

    public ProductRefDto toProductRef(
            Long id,
            String name,
            String namePt,
            String category,
            String categoryPt,
            String defaultUnit
    ) {
        return new ProductRefDto(id, name, namePt, category, categoryPt, defaultUnit);
    }
}
