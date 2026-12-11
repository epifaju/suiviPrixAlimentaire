// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/CityController.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Endpoints REST référentiel villes
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.city.CityRequest;
import com.foodprice.dto.city.CityResponse;
import com.foodprice.service.CityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Cities", description = "Référentiel des villes")
public class CityController {

    private final CityService cityService;

    @GetMapping("/api/v1/cities")
    @Operation(summary = "Liste des villes actives", description = "Consultation des villes actives")
    public ResponseEntity<ApiResponse<List<CityResponse>>> getAllCities() {
        return ResponseEntity.ok(ApiResponse.ok(cityService.getAllActiveCities()));
    }

    @GetMapping("/api/v1/cities/{id}")
    @Operation(summary = "Détail ville", description = "Consultation par identifiant")
    public ResponseEntity<ApiResponse<CityResponse>> getCityById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(cityService.getCityById(id)));
    }

    @PostMapping("/api/v1/admin/cities")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer une ville", description = "Réservé aux administrateurs")
    public ResponseEntity<ApiResponse<CityResponse>> createCity(
            @Valid @RequestBody CityRequest request,
            HttpServletRequest httpRequest
    ) {
        CityResponse response = cityService.createCity(request, resolveClientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @PutMapping("/api/v1/admin/cities/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier une ville", description = "Réservé aux administrateurs")
    public ResponseEntity<ApiResponse<CityResponse>> updateCity(
            @PathVariable Long id,
            @Valid @RequestBody CityRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                cityService.updateCity(id, request, resolveClientIp(httpRequest))
        ));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
