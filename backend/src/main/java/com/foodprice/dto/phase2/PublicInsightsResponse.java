package com.foodprice.dto.phase2;

import com.foodprice.dto.stats.ProductVolatilityDto;

import java.math.BigDecimal;
import java.util.List;

public record PublicInsightsResponse(
        long entriesToday,
        BigDecimal weeklyApprovalRate,
        List<ProductVolatilityDto> topVolatileProducts,
        List<StockShortageResponse> activeShortages,
        String disclaimer
) {
}
