// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/ValidationRuleController.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Administration des règles de validation (ADMIN)
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.price.ValidationRuleRequest;
import com.foodprice.dto.price.ValidationRuleResponse;
import com.foodprice.service.ValidationRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/rules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Validation Rules", description = "Règles de cohérence des prix")
public class ValidationRuleController {

    private final ValidationRuleService validationRuleService;

    @GetMapping
    @Operation(summary = "Lister les règles de validation")
    public ResponseEntity<ApiResponse<List<ValidationRuleResponse>>> getAllRules() {
        return ResponseEntity.ok(ApiResponse.ok(validationRuleService.getAllRules()));
    }

    @PostMapping
    @Operation(summary = "Créer une règle")
    public ResponseEntity<ApiResponse<ValidationRuleResponse>> createRule(
            @Valid @RequestBody ValidationRuleRequest request,
            HttpServletRequest httpRequest
    ) {
        ValidationRuleResponse response = validationRuleService.createRule(request, resolveClientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une règle")
    public ResponseEntity<ApiResponse<ValidationRuleResponse>> updateRule(
            @PathVariable Long id,
            @Valid @RequestBody ValidationRuleRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                validationRuleService.updateRule(id, request, resolveClientIp(httpRequest))
        ));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Désactiver une règle (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deactivateRule(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        validationRuleService.deactivateRule(id, resolveClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok(null, "Validation rule deactivated"));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
