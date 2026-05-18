// ============================================================
// Fichier : backend/src/main/java/com/foodprice/util/MedianUtils.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Calcul de médiane pour détection d'anomalies
// ============================================================
package com.foodprice.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

public final class MedianUtils {

    private MedianUtils() {
    }

    public static BigDecimal median(List<BigDecimal> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        List<BigDecimal> sorted = values.stream()
                .sorted()
                .toList();
        int size = sorted.size();
        if (size % 2 == 1) {
            return sorted.get(size / 2);
        }
        BigDecimal lower = sorted.get(size / 2 - 1);
        BigDecimal upper = sorted.get(size / 2);
        return lower.add(upper)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
    }

    public static double percentDeviation(BigDecimal value, BigDecimal reference) {
        if (value == null || reference == null || reference.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return value.subtract(reference)
                .abs()
                .multiply(BigDecimal.valueOf(100))
                .divide(reference, 4, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
