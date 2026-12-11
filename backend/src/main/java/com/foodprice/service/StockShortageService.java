package com.foodprice.service;

import com.foodprice.dto.phase2.StockShortageRequest;
import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.StockShortageReport;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.StockShortageRepository;
import com.foodprice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StockShortageService {

    private final StockShortageRepository shortageRepository;
    private final ProductRepository productRepository;
    private final MarketRepository marketRepository;
    private final UserRepository userRepository;

    public StockShortageService(
            StockShortageRepository shortageRepository,
            ProductRepository productRepository,
            MarketRepository marketRepository,
            UserRepository userRepository) {
        this.shortageRepository = shortageRepository;
        this.productRepository = productRepository;
        this.marketRepository = marketRepository;
        this.userRepository = userRepository;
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
    public StockShortageResponse dismiss(Long id) {
        StockShortageReport report = shortageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock shortage not found: " + id, "STOCK_SHORTAGE_NOT_FOUND"));
        report.setStatus(ShortageStatus.DISMISSED);
        return toResponse(shortageRepository.save(report));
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
