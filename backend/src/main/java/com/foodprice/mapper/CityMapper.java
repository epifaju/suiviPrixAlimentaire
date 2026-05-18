// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/CityMapper.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Mapping Entity City ↔ DTO
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.city.CityRequest;
import com.foodprice.dto.city.CityResponse;
import com.foodprice.entity.City;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface CityMapper {

    @Mapping(target = "isActive", source = "active")
    CityResponse toResponse(City city);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", expression = "java(request.isActive() != null ? request.isActive() : true)")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    City toEntity(CityRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", expression = "java(request.isActive() != null ? request.isActive() : city.getActive())")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(CityRequest request, @MappingTarget City city);
}
