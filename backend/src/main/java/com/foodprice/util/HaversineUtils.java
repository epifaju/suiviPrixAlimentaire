// ============================================================
// Fichier : backend/src/main/java/com/foodprice/util/HaversineUtils.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Calcul de distance géographique (km)
// ============================================================
package com.foodprice.util;

import java.math.BigDecimal;

public final class HaversineUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private HaversineUtils() {
    }

    public static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    public static boolean hasCoordinates(BigDecimal lat, BigDecimal lng) {
        return lat != null && lng != null;
    }
}
