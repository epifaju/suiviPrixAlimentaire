// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/StockShortageQueryService.java
// Étape   : P1 – Stock shortages pagination
// Rôle    : Liste paginée des signalements de rupture
// ============================================================
package com.foodprice.service;

import com.foodprice.common.PageResponse;
import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.StockShortageReport;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.repository.StockShortageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockShortageQueryService {

    private final StockShortageRepository shortageRepository;

    @Transactional(readOnly = true)
    public PageResponse<StockShortageResponse> list(
            Long marketId,
            Long cityId,
            ShortageStatus status,
            Pageable pageable
    ) {
        ShortageStatus filter = status != null ? status : ShortageStatus.REPORTED;
        Page<StockShortageResponse> page = shortageRepository
                .findFiltered(marketId, cityId, filter, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    private StockShortageResponse toResponse(StockShortageReport s) {
        return new StockShortageResponse(
                s.getId(),
                s.getProduct().getId(),
                s.getProduct().getName(),
                s.getMarket().getId(),
                s.getMarket().getName(),
                s.getMarket().getCity().getName(),
                s.getStatus(),
                s.getComment(),
                s.getReportedAt()
        );
    }
}
