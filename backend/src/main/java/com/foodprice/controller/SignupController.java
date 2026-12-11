// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/SignupController.java
// Étape   : P1 – Self-register USER
// Rôle    : Endpoint public POST /api/v1/auth/signup
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.auth.SignupRequest;
import com.foodprice.dto.auth.UserSummaryDto;
import com.foodprice.service.SignupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentification JWT")
public class SignupController {

    private final SignupService signupService;

    @PostMapping("/signup")
    @Operation(
            summary = "Inscription publique",
            description = "Crée un compte USER (rôle forcé). Pas de champ role dans le body."
    )
    public ResponseEntity<ApiResponse<UserSummaryDto>> signup(
            @Valid @RequestBody SignupRequest request,
            HttpServletRequest httpRequest
    ) {
        UserSummaryDto user = signupService.signup(request, resolveClientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(user));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
