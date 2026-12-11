package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.phase2.PriceHeatmapResponse;
import com.foodprice.dto.phase2.PublicInsightsResponse;
import com.foodprice.dto.stats.ProductVolatilityDto;
import com.foodprice.service.PublicInsightsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/insights")
@RequiredArgsConstructor
@Tag(name = "Insights", description = "Vue institutionnelle publique (Phase 2)")
public class PublicInsightsController {

    private final PublicInsightsService publicInsightsService;

    @GetMapping("/public")
    @Operation(summary = "Indicateurs agrégés pour partenaires et grand public")
    public ResponseEntity<ApiResponse<PublicInsightsResponse>> publicInsights() {
        return ResponseEntity.ok(ApiResponse.ok(publicInsightsService.getPublicInsights()));
    }

    @GetMapping("/volatility")
    @Operation(summary = "Produits les plus volatils (public, 30 j)")
    public ResponseEntity<ApiResponse<List<ProductVolatilityDto>>> volatility(
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.ok(publicInsightsService.getPublicVolatility(limit)));
    }

    @GetMapping("/heatmap")
    @Operation(summary = "Carte de chaleur prix produit × marché (7 j)")
    public ResponseEntity<ApiResponse<PriceHeatmapResponse>> heatmap(
            @RequestParam(required = false) Long cityId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(publicInsightsService.getPriceHeatmap(cityId)));
    }
}
