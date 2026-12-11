package com.foodprice.dto.phase2;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ForecastPointDto(
        LocalDate date,
        BigDecimal price,
        boolean forecast
) {
}
