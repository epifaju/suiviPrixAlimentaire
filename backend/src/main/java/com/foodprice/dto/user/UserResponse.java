// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/user/UserResponse.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : DTO réponse utilisateur (admin)
// ============================================================
package com.foodprice.dto.user;

import com.foodprice.entity.enums.UserRole;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        String phone,
        UserRole role,
        boolean isActive,
        Instant lastLogin,
        Instant createdAt
) {
}
