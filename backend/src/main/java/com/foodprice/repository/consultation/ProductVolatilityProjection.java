// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/consultation/ProductVolatilityProjection.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Projection – volatilité produit sur 30 jours
// ============================================================
package com.foodprice.repository.consultation;

import java.math.BigDecimal;

public interface ProductVolatilityProjection {

    Long getProductId();

    String getProductName();

    String getCategory();

    BigDecimal getVolatilityPct();

    BigDecimal getMinPrice();

    BigDecimal getMaxPrice();

    BigDecimal getAvgPrice();
}
