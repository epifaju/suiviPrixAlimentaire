// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/user/UserRequest.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : DTO création / mise à jour utilisateur (admin)
// ============================================================
package com.foodprice.dto.user;

import com.foodprice.entity.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserRequest(
        @NotBlank @Email String email,
        @NotBlank String fullName,
        String phone,
        @NotNull UserRole role,
        @NotNull Boolean isActive
) {
}
