// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/PushController.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.push.PushSubscriptionRequest;
import com.foodprice.dto.push.VapidPublicKeyResponse;
import com.foodprice.service.WebPushService;
import com.foodprice.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/push")
@RequiredArgsConstructor
@Tag(name = "Push", description = "Notifications Web Push")
public class PushController {

    private final WebPushService webPushService;

    @GetMapping("/vapid-key")
    @Operation(summary = "Clé publique VAPID", description = "Accessible sans authentification")
    public ResponseEntity<ApiResponse<VapidPublicKeyResponse>> getVapidPublicKey() {
        return ResponseEntity.ok(ApiResponse.ok(new VapidPublicKeyResponse(webPushService.getPublicKey())));
    }

    @PostMapping("/subscribe")
    @PreAuthorize("hasAnyRole('USER', 'COLLECTOR', 'VALIDATOR', 'ANALYST', 'ADMIN')")
    @Operation(summary = "S'abonner aux notifications push")
    public ResponseEntity<ApiResponse<Void>> subscribe(@Valid @RequestBody PushSubscriptionRequest request) {
        webPushService.subscribe(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @DeleteMapping("/unsubscribe")
    @PreAuthorize("hasAnyRole('USER', 'COLLECTOR', 'VALIDATOR', 'ANALYST', 'ADMIN')")
    @Operation(summary = "Se désabonner")
    public ResponseEntity<ApiResponse<Void>> unsubscribe(@RequestParam String endpoint) {
        webPushService.unsubscribe(endpoint);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
