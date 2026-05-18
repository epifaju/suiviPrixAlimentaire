// ============================================================
// Fichier : backend/src/main/java/com/foodprice/entity/enums/EntryStatus.java
// Étape   : 2 – Schéma base de données
// Rôle    : Enum PostgreSQL entry_status
// ============================================================
package com.foodprice.entity.enums;

public enum EntryStatus {
    DRAFT,
    PENDING,
    APPROVED,
    REJECTED,
    CORRECTED
}
