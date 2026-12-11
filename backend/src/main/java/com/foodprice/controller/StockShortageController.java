package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.phase2.StockShortageRequest;
import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.service.StockShortageService;
import com.foodprice.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stock-shortages")
@RequiredArgsConstructor
@Tag(name = "Stock shortages", description = "Signalements de rupture (Phase 2)")
public class StockShortageController {

    private final StockShortageService stockShortageService;

    @GetMapping
    @Operation(summary = "Lister les ruptures signalées")
    public ResponseEntity<ApiResponse<List<StockShortageResponse>>> list(
            @RequestParam(required = false) Long marketId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) ShortageStatus status
    ) {
        return ResponseEntity.ok(ApiResponse.ok(stockShortageService.list(marketId, cityId, status)));
    }

    @PostMapping
    @Operation(summary = "Signaler une rupture")
    public ResponseEntity<ApiResponse<StockShortageResponse>> report(
            @Valid @RequestBody StockShortageRequest request
    ) {
        StockShortageResponse response = stockShortageService.report(
                SecurityUtils.getCurrentUserId(),
                request
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @PatchMapping("/{id}/dismiss")
    @PreAuthorize("hasAnyRole('VALIDATOR', 'ADMIN')")
    @Operation(summary = "Clôturer un signalement")
    public ResponseEntity<ApiResponse<StockShortageResponse>> dismiss(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(stockShortageService.dismiss(id)));
    }
}
