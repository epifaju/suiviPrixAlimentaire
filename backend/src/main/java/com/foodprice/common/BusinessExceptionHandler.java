// ============================================================
// Fichier : backend/src/main/java/com/foodprice/common/BusinessExceptionHandler.java
// Étape   : P1 – Exceptions métier
// Rôle    : Mapping BusinessException → 422 (sans greffer GlobalExceptionHandler)
// ============================================================
package com.foodprice.common;

import com.foodprice.exception.BusinessException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class BusinessExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.error(ex.getMessage(), ex.getCode()));
    }
}
