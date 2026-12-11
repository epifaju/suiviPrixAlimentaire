// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/auth/SignupRequest.java
// Étape   : P1 – Self-register USER
// Rôle    : DTO inscription publique (rôle forcé USER)
// ============================================================
package com.foodprice.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank String fullName,
        String phone
) {
}
