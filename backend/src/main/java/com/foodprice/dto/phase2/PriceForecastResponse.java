package com.foodprice.dto.phase2;

import com.foodprice.dto.price.ProductRefDto;
import com.foodprice.dto.price.MarketRefDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PriceForecastResponse(
        ProductRefDto product,
        MarketRefDto market,
        int horizonDays,
        BigDecimal currentAvgPrice,
        BigDecimal forecastPrice,
        BigDecimal variationPct,
        String method,
        List<ForecastPointDto> points
) {
}
