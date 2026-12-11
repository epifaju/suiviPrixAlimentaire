// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/PriceController.java
// Étape   : 6 – Consultation prix & statistiques
// Rôle    : Endpoints publics de consultation des prix
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.price.BasketCompareRequest;
import com.foodprice.dto.price.BasketComparisonResponse;
import com.foodprice.dto.price.MarketPriceDto;
import com.foodprice.dto.price.MarketPriceSheetResponse;
import com.foodprice.dto.price.PriceComparisonResponse;
import com.foodprice.dto.phase2.PriceForecastResponse;
import com.foodprice.dto.price.PriceHistoryResponse;
import com.foodprice.service.PriceConsultationService;
import com.foodprice.service.PriceForecastService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prices")
@RequiredArgsConstructor
@Tag(name = "Prices", description = "Consultation publique des prix")
public class PriceController {

    private final PriceConsultationService priceConsultationService;
    private final PriceForecastService priceForecastService;

    @GetMapping("/today")
    @Operation(summary = "Prix du jour par marché", description = "Agrégats APPROVED pour un produit et une ville")
    public ResponseEntity<ApiResponse<List<MarketPriceDto>>> getPricesToday(
            @RequestParam Long productId,
            @RequestParam(required = false) Long cityId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                priceConsultationService.getPricesToday(productId, cityId)
        ));
    }

    @GetMapping("/compare")
    @Operation(summary = "Comparer les marchés", description = "Classement par prix moyen, distance optionnelle")
    public ResponseEntity<ApiResponse<PriceComparisonResponse>> comparePrices(
            @RequestParam Long productId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                priceConsultationService.comparePrices(productId, cityId, lat, lng)
        ));
    }

    @GetMapping("/history")
    @Operation(summary = "Historique et tendance", description = "Évolution sur N jours pour un produit et un marché")
    public ResponseEntity<ApiResponse<PriceHistoryResponse>> getPriceHistory(
            @RequestParam Long productId,
            @RequestParam Long marketId,
            @RequestParam(defaultValue = "30") int days
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                priceConsultationService.getPriceHistory(productId, marketId, days)
        ));
    }

    @GetMapping("/forecast")
    @Operation(summary = "Prévision de prix", description = "Régression linéaire sur l'historique approuvé (Phase 2)")
    public ResponseEntity<ApiResponse<PriceForecastResponse>> getForecast(
            @RequestParam Long productId,
            @RequestParam Long marketId,
            @RequestParam(required = false) Integer horizonDays
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                priceForecastService.forecast(productId, marketId, horizonDays)
        ));
    }

    @GetMapping("/markets/{marketId}/sheet")
    @Operation(summary = "Fiche marché", description = "Tous les prix du jour pour un marché")
    public ResponseEntity<ApiResponse<MarketPriceSheetResponse>> getMarketPriceSheet(
            @PathVariable Long marketId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                priceConsultationService.getMarketPriceSheet(marketId)
        ));
    }

    @PostMapping("/basket/compare")
    @Operation(summary = "Comparer un panier", description = "Coût total du panier par marché pour une ville")
    public ResponseEntity<ApiResponse<BasketComparisonResponse>> compareBasket(
            @Valid @RequestBody BasketCompareRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                priceConsultationService.getBasketComparison(request)
        ));
    }
}
