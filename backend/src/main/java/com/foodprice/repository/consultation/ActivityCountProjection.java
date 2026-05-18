// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/consultation/ActivityCountProjection.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Projection – activité par entité
// ============================================================
package com.foodprice.repository.consultation;

public interface ActivityCountProjection {

    Long getEntityId();

    String getEntityName();

    Long getEntryCount();
}
