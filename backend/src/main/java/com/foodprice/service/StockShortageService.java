// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/StockShortageService.java
// Étape   : P0 – Shortages confirm
// Rôle    : Signalement, confirmation et clôture des ruptures de stock
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.phase2.StockShortageRequest;
import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.StockShortageReport;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.exception.UnprocessableValidationException;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.StockShortageRepository;
import com.foodprice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class StockShortageService {

    private final StockShortageRepository shortageRepository;
    private final ProductRepository productRepository;
    private final MarketRepository marketRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public StockShortageService(
            StockShortageRepository shortageRepository,
            ProductRepository productRepository,
            MarketRepository marketRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.shortageRepository = shortageRepository;
        this.productRepository = productRepository;
        this.marketRepository = marketRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public StockShortageResponse report(Long reporterUserId, StockShortageRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.productId(), "PRODUCT_NOT_FOUND"));
        Market market = marketRepository.findById(request.marketId())
                .orElseThrow(() -> new ResourceNotFoundException("Market not found: " + request.marketId(), "MARKET_NOT_FOUND"));
        User reporter = userRepository.findById(reporterUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + reporterUserId, "USER_NOT_FOUND"));

        StockShortageReport report = new StockShortageReport();
        report.setProduct(product);
        report.setMarket(market);
        report.setReporter(reporter);
        report.setComment(request.comment());
        report.setStatus(ShortageStatus.REPORTED);
        return toResponse(shortageRepository.save(report));
    }

    /**
     * Liste non paginée conservée pour compatibilité frontend Phase 2
     * ({@code ApiResponse<StockShortageResponse[]>} dans usePhase2).
     * Pagination PageResponse à brancher avec l'agent frontend.
     */
    @Transactional(readOnly = true)
    public List<StockShortageResponse> list(Long marketId, Long cityId, ShortageStatus status) {
        ShortageStatus filter = status != null ? status : ShortageStatus.REPORTED;
        List<StockShortageReport> reports;
        if (marketId != null) {
            reports = shortageRepository.findByMarket_IdAndStatusOrderByReportedAtDesc(marketId, filter);
        } else if (cityId != null) {
            reports = shortageRepository.findByMarket_City_IdAndStatusOrderByReportedAtDesc(cityId, filter);
        } else {
            reports = shortageRepository.findByStatusOrderByReportedAtDesc(filter);
        }
        return reports.stream().map(this::toResponse).toList();
    }

    @Transactional
    public StockShortageResponse confirm(Long id, Long reviewerUserId, String ipAddress) {
        StockShortageReport report = requireReported(id);
        User reviewer = requireReviewer(reviewerUserId);
        report.setStatus(ShortageStatus.CONFIRMED);
        report.setReviewedAt(Instant.now());
        report.setReviewedBy(reviewer);
        StockShortageReport saved = shortageRepository.save(report);
        auditLogService.log(
                reviewerUserId,
                "STOCK_SHORTAGE_CONFIRMED",
                "stock_shortage_reports",
                saved.getId(),
                "{\"status\":\"CONFIRMED\"}",
                ipAddress
        );
        return toResponse(saved);
    }

    @Transactional
    public StockShortageResponse dismiss(Long id, Long reviewerUserId, String ipAddress) {
        StockShortageReport report = requireReported(id);
        User reviewer = requireReviewer(reviewerUserId);
        report.setStatus(ShortageStatus.DISMISSED);
        report.setReviewedAt(Instant.now());
        report.setReviewedBy(reviewer);
        StockShortageReport saved = shortageRepository.save(report);
        auditLogService.log(
                reviewerUserId,
                "STOCK_SHORTAGE_DISMISSED",
                "stock_shortage_reports",
                saved.getId(),
                "{\"status\":\"DISMISSED\"}",
                ipAddress
        );
        return toResponse(saved);
    }

    private StockShortageReport requireReported(Long id) {
        StockShortageReport report = shortageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stock shortage not found: " + id,
                        "STOCK_SHORTAGE_NOT_FOUND"
                ));
        if (report.getStatus() != ShortageStatus.REPORTED) {
            throw new UnprocessableValidationException(
                    "Stock shortage is already " + report.getStatus(),
                    "STOCK_SHORTAGE_ALREADY_REVIEWED"
            );
        }
        return report;
    }

    private User requireReviewer(Long reviewerUserId) {
        if (reviewerUserId == null) {
            throw new UnprocessableValidationException(
                    "Authenticated reviewer required",
                    "REVIEWER_REQUIRED"
            );
        }
        return userRepository.findById(reviewerUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: " + reviewerUserId,
                        "USER_NOT_FOUND"
                ));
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
