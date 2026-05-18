// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/consultation/BasketMarketPriceProjection.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Projection native – prix panier par marché / produit
// ============================================================
package com.foodprice.repository.consultation;

import java.math.BigDecimal;

public interface BasketMarketPriceProjection {

    Long getMarketId();

    String getMarketName();

    String getMarketType();

    String getCityName();

    Long getProductId();

    String getProductName();

    BigDecimal getAvgPrice();

    String getUnit();

    BigDecimal getLat();

    BigDecimal getLng();
}
