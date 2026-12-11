package com.foodprice.repository.consultation;

import java.math.BigDecimal;

public interface PriceHeatmapProjection {

    Long getProductId();

    String getProductName();

    String getNamePt();

    Long getMarketId();

    String getMarketName();

    BigDecimal getAvgPrice();
}
