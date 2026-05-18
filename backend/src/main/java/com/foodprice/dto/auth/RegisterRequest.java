// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/auth/RegisterRequest.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : DTO création d'utilisateur (admin)
// ============================================================
package com.foodprice.dto.auth;

import com.foodprice.entity.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank String fullName,
        String phone,
        UserRole role
) {
}
