// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/MarketController.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Endpoints REST référentiel marchés
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.common.PageResponse;
import com.foodprice.dto.market.MarketRequest;
import com.foodprice.dto.market.MarketResponse;
import com.foodprice.service.MarketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
@Tag(name = "Markets", description = "Référentiel des marchés")
public class MarketController {

    private static final int MAX_PAGE_SIZE = 50;

    private final MarketService marketService;

    @GetMapping("/api/v1/markets")
    @Operation(summary = "Liste des marchés", description = "Consultation publique paginée avec filtres")
    public ResponseEntity<ApiResponse<PageResponse<MarketResponse>>> getAllMarkets(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name,asc") String sort
    ) {
        Pageable pageable = buildPageable(page, size, sort);
        var result = marketService.getAllMarkets(cityId, type, active, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/api/v1/markets/nearby")
    @Operation(summary = "Marchés à proximité", description = "Recherche par coordonnées GPS (formule Haversine)")
    public ResponseEntity<ApiResponse<PageResponse<MarketResponse>>> getNearbyMarkets(
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lng,
            @RequestParam(defaultValue = "5") double radiusKm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE));
        var result = marketService.getNearbyMarkets(lat, lng, radiusKm, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/api/v1/markets/{id}")
    @Operation(summary = "Détail marché", description = "Consultation publique par identifiant")
    public ResponseEntity<ApiResponse<MarketResponse>> getMarketById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(marketService.getMarketById(id)));
    }

    @PostMapping("/api/v1/admin/markets")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un marché", description = "Réservé aux administrateurs")
    public ResponseEntity<ApiResponse<MarketResponse>> createMarket(
            @Valid @RequestBody MarketRequest request,
            HttpServletRequest httpRequest
    ) {
        MarketResponse response = marketService.createMarket(request, resolveClientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @PutMapping("/api/v1/admin/markets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un marché", description = "Réservé aux administrateurs")
    public ResponseEntity<ApiResponse<MarketResponse>> updateMarket(
            @PathVariable Long id,
            @Valid @RequestBody MarketRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                marketService.updateMarket(id, request, resolveClientIp(httpRequest))
        ));
    }

    @DeleteMapping("/api/v1/admin/markets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Désactiver un marché", description = "Soft delete – administrateurs uniquement")
    public ResponseEntity<ApiResponse<Void>> deactivateMarket(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        marketService.deactivateMarket(id, resolveClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok(null, "Market deactivated"));
    }

    private Pageable buildPageable(int page, int size, String sort) {
        int cappedSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String[] sortParts = sort.split(",");
        String property = sortParts[0];
        Sort.Direction direction = sortParts.length > 1 && sortParts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return PageRequest.of(Math.max(page, 0), cappedSize, Sort.by(direction, property));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
