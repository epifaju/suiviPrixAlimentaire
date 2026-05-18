// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/UserController.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Endpoints REST gestion utilisateurs
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.common.PageResponse;
import com.foodprice.dto.user.ChangePasswordRequest;
import com.foodprice.dto.user.UserRequest;
import com.foodprice.dto.user.UserResponse;
import com.foodprice.service.UserService;
import com.foodprice.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Users", description = "Gestion des utilisateurs")
public class UserController {

    private static final int MAX_PAGE_SIZE = 50;

    private final UserService userService;

    @GetMapping("/api/v1/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Liste des utilisateurs")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        Pageable pageable = buildPageable(page, size, sort);
        var result = userService.getAllUsers(role, active, search, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/api/v1/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Détail utilisateur")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(id)));
    }

    @PostMapping("/api/v1/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Créer un utilisateur")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserRequest request,
            HttpServletRequest httpRequest
    ) {
        UserService.UserCreateResult result = userService.createUser(request, resolveClientIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                result.user(),
                "User created. Temporary password: " + result.temporaryPassword()
        ));
    }

    @PutMapping("/api/v1/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier un utilisateur")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                userService.updateUser(id, request, resolveClientIp(httpRequest))
        ));
    }

    @DeleteMapping("/api/v1/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Désactiver un utilisateur", description = "Soft delete")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        userService.deactivateUser(id, resolveClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok(null, "User deactivated"));
    }

    @PostMapping("/api/v1/admin/users/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Réinitialiser le mot de passe")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        String temporaryPassword = userService.resetPassword(id, resolveClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok(null, "Temporary password: " + temporaryPassword));
    }

    @PostMapping("/api/v1/users/me/change-password")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Changer son mot de passe")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        Long userId = SecurityUtils.getCurrentUserId();
        userService.changePassword(userId, request, resolveClientIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok(null, "Password updated"));
    }

    private Pageable buildPageable(int page, int size, String sort) {
        int cappedSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String[] sortParts = sort.split(",");
        String property = sortParts[0];
        Sort.Direction direction = sortParts.length > 1 && sortParts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return PageRequest.of(Math.max(page, 0), cappedSize, Sort.by(direction, property));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
