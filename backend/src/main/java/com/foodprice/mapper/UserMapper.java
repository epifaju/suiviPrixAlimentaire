// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/UserMapper.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Mapping Entity User ↔ UserSummaryDto
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.auth.UserSummaryDto;
import com.foodprice.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "active", source = "active")
    UserSummaryDto toSummary(User user);
}
