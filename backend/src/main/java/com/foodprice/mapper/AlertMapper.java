// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/AlertMapper.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.alert.AlertNotificationResponse;
import com.foodprice.dto.alert.AlertRequest;
import com.foodprice.dto.alert.AlertResponse;
import com.foodprice.dto.price.CityRefDto;
import com.foodprice.dto.price.MarketRefDto;
import com.foodprice.dto.price.ProductRefDto;
import com.foodprice.entity.Alert;
import com.foodprice.entity.AlertNotification;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import com.foodprice.entity.Product;
import com.foodprice.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AlertMapper {

    public AlertResponse toResponse(Alert alert) {
        Product product = alert.getProduct();
        Market market = alert.getMarket();
        City city = alert.getCity();
        return new AlertResponse(
                alert.getId(),
                new ProductRefDto(
                        product.getId(),
                        product.getName(),
                        product.getNamePt(),
                        product.getCategory(),
                        product.getCategoryPt(),
                        product.getDefaultUnit()
                ),
                market != null
                        ? new MarketRefDto(market.getId(), market.getName(), market.getMarketType().name(), cityName(market))
                        : null,
                city != null ? new CityRefDto(city.getId(), city.getName()) : null,
                alert.getThresholdType(),
                alert.getThresholdValue(),
                alert.getChannel(),
                Boolean.TRUE.equals(alert.getActive()),
                alert.getLastTriggered(),
                alert.getCreatedAt()
        );
    }

    public AlertNotificationResponse toNotificationResponse(AlertNotification notification) {
        Alert alert = notification.getAlert();
        return new AlertNotificationResponse(
                notification.getId(),
                alert.getId(),
                alert.getProduct().getName(),
                notification.getTriggeredAt(),
                notification.getPriceValue(),
                notification.getChannel(),
                Boolean.TRUE.equals(notification.getSent())
        );
    }

    public void applyRequest(Alert alert, AlertRequest request, Product product, Market market, City city) {
        alert.setProduct(product);
        alert.setMarket(market);
        alert.setCity(city);
        alert.setThresholdType(request.thresholdType());
        alert.setThresholdValue(request.thresholdValue());
        alert.setChannel(request.channelOrDefault());
        if (request.isActive() != null) {
            alert.setActive(request.isActive());
        }
    }

    public Alert newEntity(AlertRequest request, User user, Product product, Market market, City city) {
        Alert alert = new Alert();
        alert.setUser(user);
        alert.setActive(true);
        applyRequest(alert, request, product, market, city);
        return alert;
    }

    private String cityName(Market market) {
        return market.getCity() != null ? market.getCity().getName() : null;
    }
}
