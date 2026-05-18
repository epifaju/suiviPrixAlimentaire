// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/auth/UserSummaryDto.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : DTO résumé utilisateur (réponses auth)
// ============================================================
package com.foodprice.dto.auth;

import com.foodprice.entity.enums.UserRole;

public record UserSummaryDto(
        Long id,
        String email,
        String fullName,
        UserRole role,
        String phone,
        boolean active
) {
}
