// ============================================================
// Fichier : backend/src/main/java/com/foodprice/common/PageResponse.java
// Étape   : 1 – Initialisation projet
// Rôle    : Wrapper de pagination pour les listes
// ============================================================
package com.foodprice.common;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long total,
        int totalPages
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
