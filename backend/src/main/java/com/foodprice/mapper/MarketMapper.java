// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/MarketMapper.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Mapping Entity Market ↔ DTO
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.market.CityDto;
import com.foodprice.dto.market.MarketRequest;
import com.foodprice.dto.market.MarketResponse;
import com.foodprice.entity.City;
import com.foodprice.entity.Market;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface MarketMapper {

    @Mapping(target = "city", source = "city")
    @Mapping(target = "schedule", expression = "java(com.foodprice.util.JsonUtils.scheduleFromJson(market.getSchedule()))")
    @Mapping(target = "isActive", source = "active")
    @Mapping(target = "priceCount", ignore = true)
    MarketResponse toResponse(Market market);

    CityDto toCityDto(City city);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "schedule", expression = "java(com.foodprice.util.JsonUtils.toJson(request.schedule() != null ? request.schedule() : java.util.Map.of()))")
    @Mapping(target = "marketType", expression = "java(request.marketType() != null ? request.marketType() : com.foodprice.entity.enums.MarketType.DAILY)")
    @Mapping(target = "active", expression = "java(request.isActive() != null ? request.isActive() : true)")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Market toEntity(MarketRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "schedule", expression = "java(request.schedule() != null ? com.foodprice.util.JsonUtils.toJson(request.schedule()) : market.getSchedule())")
    @Mapping(target = "marketType", expression = "java(request.marketType() != null ? request.marketType() : market.getMarketType())")
    @Mapping(target = "active", expression = "java(request.isActive() != null ? request.isActive() : market.getActive())")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(MarketRequest request, @MappingTarget Market market);
}
