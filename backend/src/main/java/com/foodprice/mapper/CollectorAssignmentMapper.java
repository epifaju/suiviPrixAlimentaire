// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/CollectorAssignmentMapper.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Mapping Entity CollectorAssignment ↔ DTO
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.price.CollectorAssignmentResponse;
import com.foodprice.entity.CollectorAssignment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = MarketMapper.class)
public interface CollectorAssignmentMapper {

    @Mapping(target = "market", source = "market")
    @Mapping(target = "active", source = "active")
    CollectorAssignmentResponse toResponse(CollectorAssignment assignment);
}
