// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/consultation/MarketPriceTodayProjection.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Projection native – prix du jour par marché
// ============================================================
package com.foodprice.repository.consultation;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface MarketPriceTodayProjection {

    Long getMarketId();

    String getMarketName();

    String getMarketType();

    String getCityName();

    BigDecimal getMinPrice();

    BigDecimal getMaxPrice();

    BigDecimal getAvgPrice();

    String getUnit();

    Long getEntryCount();

    BigDecimal getConfidenceScore();

    LocalDate getPriceDate();

    BigDecimal getLat();

    BigDecimal getLng();
}
