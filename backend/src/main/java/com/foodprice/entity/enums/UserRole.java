// ============================================================
// Fichier : backend/src/main/java/com/foodprice/entity/enums/UserRole.java
// Étape   : 2 – Schéma base de données
// Rôle    : Enum PostgreSQL user_role
// ============================================================
package com.foodprice.entity.enums;

public enum UserRole {
    VISITOR,
    USER,
    COLLECTOR,
    VALIDATOR,
    ANALYST,
    ADMIN
}
