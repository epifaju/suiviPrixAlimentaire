package com.foodprice.dto.phase2;

import java.util.List;

public record PriceHeatmapResponse(
        Long cityId,
        List<PriceHeatmapCellDto> cells
) {
}
