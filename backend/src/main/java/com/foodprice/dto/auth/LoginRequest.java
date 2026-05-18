// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/auth/LoginRequest.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : DTO requête de connexion
// ============================================================
package com.foodprice.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {
}
