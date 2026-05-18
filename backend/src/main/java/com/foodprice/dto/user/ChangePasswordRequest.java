// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/user/ChangePasswordRequest.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : DTO changement de mot de passe (compte courant)
// ============================================================
package com.foodprice.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8) String newPassword
) {
}
