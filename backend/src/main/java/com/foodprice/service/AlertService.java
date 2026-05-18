// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/AlertService.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.alert.AlertNotificationResponse;
import com.foodprice.dto.alert.AlertRequest;
import com.foodprice.dto.alert.AlertResponse;
import com.foodprice.entity.Alert;
import com.foodprice.entity.AlertNotification;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.ThresholdType;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.AlertMapper;
import com.foodprice.repository.AlertNotificationRepository;
import com.foodprice.repository.AlertRepository;
import com.foodprice.repository.CityRepository;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.UserRepository;
import com.foodprice.repository.alert.AlertPriceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;
    private final AlertNotificationRepository alertNotificationRepository;
    private final AlertPriceRepository alertPriceRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final MarketRepository marketRepository;
    private final CityRepository cityRepository;
    private final AlertMapper alertMapper;
    private final WebPushService webPushService;

    @Transactional(readOnly = true)
    public List<AlertResponse> getUserAlerts(Long userId) {
        return alertRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(alertMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlertNotificationResponse> getRecentNotifications(Long userId) {
        return alertNotificationRepository
                .findRecentByUserId(userId, PageRequest.of(0, 10)).stream()
                .map(alertMapper::toNotificationResponse)
                .toList();
    }

    @Transactional
    public AlertResponse createAlert(AlertRequest request, Long userId) {
        User user = loadUser(userId);
        Product product = loadProduct(request.productId());
        Market market = request.marketId() != null ? loadMarket(request.marketId()) : null;
        City city = request.cityId() != null ? loadCity(request.cityId()) : null;
        Alert alert = alertRepository.save(alertMapper.newEntity(request, user, product, market, city));
        return alertMapper.toResponse(alert);
    }

    @Transactional
    public AlertResponse updateAlert(Long alertId, AlertRequest request, Long userId) {
        Alert alert = loadOwnedAlert(alertId, userId);
        Product product = loadProduct(request.productId());
        Market market = request.marketId() != null ? loadMarket(request.marketId()) : null;
        City city = request.cityId() != null ? loadCity(request.cityId()) : null;
        alertMapper.applyRequest(alert, request, product, market, city);
        return alertMapper.toResponse(alert);
    }

    @Transactional
    public AlertResponse setAlertActive(Long alertId, boolean active, Long userId) {
        Alert alert = loadOwnedAlert(alertId, userId);
        alert.setActive(active);
        return alertMapper.toResponse(alert);
    }

    @Transactional
    public void deleteAlert(Long alertId, Long userId) {
        Alert alert = loadOwnedAlert(alertId, userId);
        alertRepository.delete(alert);
    }

    @Transactional
    public void processAlerts(LocalDate date) {
        List<Alert> alerts = alertRepository.findAllActiveWithRelations();
        for (Alert alert : alerts) {
            try {
                evaluateAndTrigger(alert, date);
            } catch (Exception ex) {
                log.warn("Failed to process alert {}: {}", alert.getId(), ex.getMessage());
            }
        }
    }

    private void evaluateAndTrigger(Alert alert, LocalDate date) {
        Long marketId = alert.getMarket() != null ? alert.getMarket().getId() : null;
        Long cityId = alert.getCity() != null ? alert.getCity().getId() : null;

        BigDecimal todayPrice = alertPriceRepository.findAvgPriceForAlert(
                alert.getProduct().getId(), marketId, cityId, date);
        if (todayPrice == null) {
            return;
        }

        if (!isTriggered(alert, todayPrice, marketId, cityId, date)) {
            return;
        }

        AlertNotification notification = new AlertNotification();
        notification.setAlert(alert);
        notification.setTriggeredAt(Instant.now());
        notification.setPriceValue(todayPrice);
        notification.setChannel(alert.getChannel());
        notification.setSent(false);
        alertNotificationRepository.save(notification);

        alert.setLastTriggered(Instant.now());

        String title = "Alerte prix — " + alert.getProduct().getName();
        String body = buildNotificationBody(alert, todayPrice);
        String url = "/prix/" + alert.getProduct().getId();
        webPushService.sendNotification(alert.getUser().getId(), title, body, url);
        notification.setSent(true);
    }

    private boolean isTriggered(Alert alert, BigDecimal todayPrice, Long marketId, Long cityId, LocalDate date) {
        ThresholdType type = alert.getThresholdType();
        BigDecimal threshold = alert.getThresholdValue();
        return switch (type) {
            case ABOVE -> todayPrice.compareTo(threshold) > 0;
            case BELOW -> todayPrice.compareTo(threshold) < 0;
            case VARIATION_PCT -> {
                LocalDate from = date.minusDays(7);
                BigDecimal reference = alertPriceRepository.findAvgPriceOverPeriod(
                        alert.getProduct().getId(), marketId, cityId, from, date.minusDays(1));
                if (reference == null || reference.compareTo(BigDecimal.ZERO) == 0) {
                    yield false;
                }
                BigDecimal variationPct = todayPrice.subtract(reference)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(reference, 2, RoundingMode.HALF_UP)
                        .abs();
                yield variationPct.compareTo(threshold) >= 0;
            }
        };
    }

    private String buildNotificationBody(Alert alert, BigDecimal price) {
        return switch (alert.getThresholdType()) {
            case ABOVE -> "Prix du jour " + price + " au-dessus du seuil " + alert.getThresholdValue();
            case BELOW -> "Prix du jour " + price + " en dessous du seuil " + alert.getThresholdValue();
            case VARIATION_PCT -> "Variation supérieure à " + alert.getThresholdValue() + "% — prix " + price;
        };
    }

    private Alert loadOwnedAlert(Long alertId, Long userId) {
        return alertRepository.findByIdAndUserId(alertId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId, "ALERT_NOT_FOUND"));
    }

    private User loadUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    private Product loadProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId, "PRODUCT_NOT_FOUND"));
    }

    private Market loadMarket(Long marketId) {
        return marketRepository.findByIdWithCity(marketId)
                .orElseThrow(() -> new ResourceNotFoundException("Market not found: " + marketId, "MARKET_NOT_FOUND"));
    }

    private City loadCity(Long cityId) {
        return cityRepository.findById(cityId)
                .orElseThrow(() -> new ResourceNotFoundException("City not found: " + cityId, "CITY_NOT_FOUND"));
    }
}
