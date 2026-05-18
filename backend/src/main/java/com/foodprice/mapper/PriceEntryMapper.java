// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/PriceEntryMapper.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Mapping Entity PriceEntry ↔ DTO
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.price.PriceEntryResponse;
import com.foodprice.entity.PriceEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ProductMapper.class, MarketMapper.class, UserMapper.class})
public interface PriceEntryMapper {

    @Mapping(target = "validations", ignore = true)
    PriceEntryResponse toResponse(PriceEntry entry);
}
