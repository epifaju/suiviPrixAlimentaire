// ============================================================
// Fichier : backend/src/main/java/com/foodprice/common/PriceExceptionHandler.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Gestion des exceptions du module prix (sans modifier GlobalExceptionHandler)
// ============================================================
package com.foodprice.common;

import com.foodprice.exception.DuplicateEntryException;
import com.foodprice.exception.InvalidEntryStateException;
import com.foodprice.exception.UnprocessableValidationException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class PriceExceptionHandler {

    @ExceptionHandler(DuplicateEntryException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicate(DuplicateEntryException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage(), ex.getCode()));
    }

    @ExceptionHandler(InvalidEntryStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidState(InvalidEntryStateException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage(), ex.getCode()));
    }

    @ExceptionHandler(UnprocessableValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnprocessable(UnprocessableValidationException ex) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.error(ex.getMessage(), ex.getCode()));
    }
}
