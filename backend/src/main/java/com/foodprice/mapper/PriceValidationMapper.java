// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/PriceValidationMapper.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Mapping Entity PriceValidation ↔ DTO
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.price.ValidationResponse;
import com.foodprice.entity.PriceValidation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface PriceValidationMapper {

    @Mapping(target = "validator", source = "validator")
    ValidationResponse toResponse(PriceValidation validation);
}
