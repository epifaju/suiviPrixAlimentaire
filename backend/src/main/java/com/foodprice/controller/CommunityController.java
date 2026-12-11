package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.price.PriceEntryRequest;
import com.foodprice.dto.price.PriceEntryResponse;
import com.foodprice.service.CommunityPriceService;
import com.foodprice.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/community")
@RequiredArgsConstructor
@Tag(name = "Community", description = "Contributions communautaires (Phase 2)")
public class CommunityController {

    private final CommunityPriceService communityPriceService;

    @PostMapping("/prices")
    @PreAuthorize("hasAnyRole('USER', 'COLLECTOR', 'VALIDATOR', 'ANALYST', 'ADMIN')")
    @Operation(summary = "Soumettre un prix communautaire", description = "Max 5 contributions / jour / utilisateur")
    public ResponseEntity<ApiResponse<PriceEntryResponse>> submitPrice(
            @Valid @RequestBody PriceEntryRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = httpRequest.getRemoteAddr();
        PriceEntryResponse response = communityPriceService.submit(
                request,
                SecurityUtils.getCurrentUserId(),
                ip
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }
}
