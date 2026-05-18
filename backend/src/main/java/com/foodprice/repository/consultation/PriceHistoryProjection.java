// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/consultation/PriceHistoryProjection.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Projection native – historique agrégé par jour
// ============================================================
package com.foodprice.repository.consultation;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PriceHistoryProjection {

    LocalDate getPriceDate();

    BigDecimal getAvgPrice();

    BigDecimal getMinPrice();

    BigDecimal getMaxPrice();

    Long getEntryCount();
}
