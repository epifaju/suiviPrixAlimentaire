// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/price/PriceEntryResponse.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : DTO réponse détaillée d'un relevé de prix
// ============================================================
package com.foodprice.dto.price;

import com.foodprice.dto.auth.UserSummaryDto;
import com.foodprice.dto.market.MarketResponse;
import com.foodprice.dto.product.ProductResponse;
import com.foodprice.entity.enums.EntrySource;
import com.foodprice.entity.enums.EntryStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PriceEntryResponse(
        Long id,
        ProductResponse product,
        MarketResponse market,
        UserSummaryDto collector,
        BigDecimal price,
        String unit,
        LocalDate priceDate,
        EntryStatus status,
        EntrySource source,
        BigDecimal confidenceScore,
        String comment,
        String photoUrl,
        List<ValidationResponse> validations,
        Instant createdAt
) {
}
