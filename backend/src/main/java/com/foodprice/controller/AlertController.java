// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/AlertController.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.alert.AlertNotificationResponse;
import com.foodprice.dto.alert.AlertRequest;
import com.foodprice.dto.alert.AlertResponse;
import com.foodprice.service.AlertService;
import com.foodprice.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/me/alerts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'COLLECTOR', 'VALIDATOR', 'ANALYST', 'ADMIN')")
@Tag(name = "Alerts", description = "Alertes de prix de l'utilisateur")
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    @Operation(summary = "Lister mes alertes")
    public ResponseEntity<ApiResponse<List<AlertResponse>>> getMyAlerts() {
        return ResponseEntity.ok(ApiResponse.ok(alertService.getUserAlerts(SecurityUtils.getCurrentUserId())));
    }

    @GetMapping("/notifications")
    @Operation(summary = "Historique des notifications (10 dernières)")
    public ResponseEntity<ApiResponse<List<AlertNotificationResponse>>> getNotifications() {
        return ResponseEntity.ok(ApiResponse.ok(
                alertService.getRecentNotifications(SecurityUtils.getCurrentUserId())
        ));
    }

    @PostMapping
    @Operation(summary = "Créer une alerte")
    public ResponseEntity<ApiResponse<AlertResponse>> createAlert(@Valid @RequestBody AlertRequest request) {
        AlertResponse created = alertService.createAlert(request, SecurityUtils.getCurrentUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une alerte")
    public ResponseEntity<ApiResponse<AlertResponse>> updateAlert(
            @PathVariable Long id,
            @Valid @RequestBody AlertRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                alertService.updateAlert(id, request, SecurityUtils.getCurrentUserId())
        ));
    }

    @PatchMapping("/{id}/active")
    @Operation(summary = "Activer ou désactiver une alerte")
    public ResponseEntity<ApiResponse<AlertResponse>> toggleAlert(
            @PathVariable Long id,
            @RequestParam boolean active
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                alertService.setAlertActive(id, active, SecurityUtils.getCurrentUserId())
        ));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une alerte")
    public ResponseEntity<ApiResponse<Void>> deleteAlert(@PathVariable Long id) {
        alertService.deleteAlert(id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
