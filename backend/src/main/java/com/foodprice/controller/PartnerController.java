package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.phase2.PartnerPriceRowDto;
import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.service.PartnerExportService;
import com.foodprice.service.StockShortageService;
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
@RequestMapping("/api/v1/partner")
@RequiredArgsConstructor
@Tag(name = "Partner API", description = "Export institutionnel (clé X-API-Key)")
public class PartnerController {

    private final PartnerExportService partnerExportService;
    private final StockShortageService stockShortageService;

    @GetMapping("/prices/today")
    @Operation(summary = "Export prix du jour pour tous les produits actifs")
    public ResponseEntity<ApiResponse<List<PartnerPriceRowDto>>> exportToday(
            @RequestParam(required = false) Long cityId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(partnerExportService.exportTodayPrices(cityId)));
    }

    @GetMapping("/stock-shortages")
    @Operation(summary = "Ruptures actives")
    public ResponseEntity<ApiResponse<List<StockShortageResponse>>> shortages(
            @RequestParam(required = false) Long cityId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                stockShortageService.list(null, cityId, ShortageStatus.REPORTED)
        ));
    }
}
