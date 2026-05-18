// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/consultation/MarketProductPriceProjection.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Projection native – prix produit sur un marché
// ============================================================
package com.foodprice.repository.consultation;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface MarketProductPriceProjection {

    Long getProductId();

    String getProductName();

    String getProductNamePt();

    String getCategory();

    String getCategoryPt();

    String getDefaultUnit();

    BigDecimal getAvgPrice();

    BigDecimal getMinPrice();

    BigDecimal getMaxPrice();

    String getUnit();

    Long getEntryCount();

    BigDecimal getConfidenceScore();

    LocalDate getPriceDate();
}
