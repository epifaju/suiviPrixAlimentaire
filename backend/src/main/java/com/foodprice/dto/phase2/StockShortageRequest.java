package com.foodprice.dto.phase2;

import jakarta.validation.constraints.NotNull;

public record StockShortageRequest(
        @NotNull Long productId,
        @NotNull Long marketId,
        String comment
) {
}
