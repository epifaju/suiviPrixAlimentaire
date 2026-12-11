package com.foodprice.dto.phase2;

import java.math.BigDecimal;

public record PriceHeatmapCellDto(
        Long productId,
        String productName,
        String namePt,
        Long marketId,
        String marketName,
        BigDecimal avgPrice,
        double intensity
) {
}
