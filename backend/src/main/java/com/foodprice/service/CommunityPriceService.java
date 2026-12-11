package com.foodprice.service;

import com.foodprice.dto.price.PriceEntryRequest;
import com.foodprice.dto.price.PriceEntryResponse;
import com.foodprice.entity.Market;
import com.foodprice.entity.PriceEntry;
import com.foodprice.entity.Product;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.EntrySource;
import com.foodprice.entity.enums.EntryStatus;
import com.foodprice.exception.CommunityLimitException;
import com.foodprice.exception.DuplicateEntryException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.PriceEntryRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class CommunityPriceService {

    private static final int DAILY_LIMIT = 5;

    private final PriceEntryRepository priceEntryRepository;
    private final ProductRepository productRepository;
    private final MarketRepository marketRepository;
    private final UserRepository userRepository;
    private final AnomalyDetectionService anomalyDetectionService;
    private final AuditLogService auditLogService;
    private final PriceEntryService priceEntryService;

    @Transactional
    public PriceEntryResponse submit(PriceEntryRequest request, Long userId, String ipAddress) {
        Instant dayStart = Instant.now().truncatedTo(ChronoUnit.DAYS);
        long todayCount = priceEntryRepository.countByCollectorAndSourceSince(
                userId, EntrySource.COMMUNITY, dayStart);
        if (todayCount >= DAILY_LIMIT) {
            throw new CommunityLimitException("Community contribution limit reached (max " + DAILY_LIMIT + "/day)");
        }

        if (anomalyDetectionService.isDuplicate(request, userId)) {
            throw new DuplicateEntryException("Duplicate price entry within 30 minutes");
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.productId(), "PRODUCT_NOT_FOUND"));
        Market market = marketRepository.findById(request.marketId())
                .orElseThrow(() -> new ResourceNotFoundException("Market not found: " + request.marketId(), "MARKET_NOT_FOUND"));
        User reporter = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId, "USER_NOT_FOUND"));

        PriceEntry entry = new PriceEntry();
        entry.setProduct(product);
        entry.setMarket(market);
        entry.setCollector(reporter);
        entry.setPrice(request.price());
        entry.setUnit(request.unit());
        entry.setPriceDate(request.priceDate());
        entry.setStatus(EntryStatus.PENDING);
        entry.setSource(EntrySource.COMMUNITY);
        entry.setPhotoUrl(request.photoUrl());
        entry.setComment(request.comment());

        double score = Math.min(anomalyDetectionService.computeConfidenceScore(entry), 0.75);
        entry.setConfidenceScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));

        PriceEntry saved = priceEntryRepository.save(entry);

        auditLogService.log(
                userId,
                "COMMUNITY_PRICE_SUBMITTED",
                "price_entries",
                saved.getId(),
                "{\"productId\":" + product.getId() + ",\"marketId\":" + market.getId() + "}",
                ipAddress
        );

        return priceEntryService.getEntryById(saved.getId());
    }
}
