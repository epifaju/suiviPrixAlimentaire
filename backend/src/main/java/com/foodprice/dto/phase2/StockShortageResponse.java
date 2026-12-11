package com.foodprice.dto.phase2;

import com.foodprice.entity.enums.ShortageStatus;

import java.time.Instant;

public record StockShortageResponse(
        Long id,
        Long productId,
        String productName,
        Long marketId,
        String marketName,
        String cityName,
        ShortageStatus status,
        String comment,
        Instant reportedAt
) {
}
