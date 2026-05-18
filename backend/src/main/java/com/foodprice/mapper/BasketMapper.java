// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/BasketMapper.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.foodprice.dto.basket.BasketItemDto;
import com.foodprice.dto.basket.BasketRequest;
import com.foodprice.dto.basket.BasketResponse;
import com.foodprice.entity.Basket;
import com.foodprice.entity.User;
import com.foodprice.util.JsonUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BasketMapper {

    public BasketResponse toResponse(Basket basket) {
        return new BasketResponse(
                basket.getId(),
                basket.getName(),
                basket.getUser().getId(),
                itemsFromJson(basket.getItems()),
                basket.getCreatedAt(),
                basket.getUpdatedAt()
        );
    }

    public void applyRequest(Basket basket, BasketRequest request) {
        basket.setName(request.name());
        basket.setItems(JsonUtils.toJson(request.items()));
    }

    public Basket newEntity(BasketRequest request, User user) {
        Basket basket = new Basket();
        basket.setUser(user);
        applyRequest(basket, request);
        return basket;
    }

    public List<BasketItemDto> itemsFromJson(String json) {
        List<BasketItemDto> items = JsonUtils.fromJson(json, new TypeReference<List<BasketItemDto>>() {
        });
        return items != null ? items : List.of();
    }
}
