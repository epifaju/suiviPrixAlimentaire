// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/BasketController.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.dto.basket.BasketRequest;
import com.foodprice.dto.basket.BasketResponse;
import com.foodprice.dto.price.BasketComparisonResponse;
import com.foodprice.service.BasketService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/me/baskets")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'COLLECTOR', 'VALIDATOR', 'ANALYST', 'ADMIN')")
@Tag(name = "Baskets", description = "Paniers sauvegardés de l'utilisateur")
public class BasketController {

    private final BasketService basketService;

    @GetMapping
    @Operation(summary = "Lister mes paniers")
    public ResponseEntity<ApiResponse<List<BasketResponse>>> getMyBaskets() {
        return ResponseEntity.ok(ApiResponse.ok(basketService.getUserBaskets(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping
    @Operation(summary = "Créer un panier")
    public ResponseEntity<ApiResponse<BasketResponse>> createBasket(@Valid @RequestBody BasketRequest request) {
        BasketResponse created = basketService.createBasket(request, SecurityUtils.getCurrentUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un panier")
    public ResponseEntity<ApiResponse<BasketResponse>> updateBasket(
            @PathVariable Long id,
            @Valid @RequestBody BasketRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                basketService.updateBasket(id, request, SecurityUtils.getCurrentUserId())
        ));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un panier")
    public ResponseEntity<ApiResponse<Void>> deleteBasket(@PathVariable Long id) {
        basketService.deleteBasket(id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/{id}/compare")
    @Operation(summary = "Comparer un panier sauvegardé")
    public ResponseEntity<ApiResponse<BasketComparisonResponse>> compareBasket(
            @PathVariable Long id,
            @RequestParam Long cityId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                basketService.compareBasket(id, cityId, SecurityUtils.getCurrentUserId())
        ));
    }
}
