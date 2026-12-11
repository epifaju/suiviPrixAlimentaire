package com.foodprice.dto.phase2;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PartnerPriceRowDto(
        Long productId,
        String productName,
        Long marketId,
        String marketName,
        String cityName,
        BigDecimal avgPrice,
        String unit,
        LocalDate priceDate,
        BigDecimal confidenceScore
) {
}
