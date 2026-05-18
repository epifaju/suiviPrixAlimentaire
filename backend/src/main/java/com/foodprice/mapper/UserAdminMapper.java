// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/UserAdminMapper.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Mapping entité User vers DTO admin
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.user.UserResponse;
import com.foodprice.entity.User;

public final class UserAdminMapper {

    private UserAdminMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getRole(),
                Boolean.TRUE.equals(user.getActive()),
                user.getLastLogin(),
                user.getCreatedAt()
        );
    }
}
