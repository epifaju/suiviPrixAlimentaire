// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/UserService.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Gestion administrative des utilisateurs
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.user.ChangePasswordRequest;
import com.foodprice.dto.user.UserRequest;
import com.foodprice.dto.user.UserResponse;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.AuthException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.UserAdminMapper;
import com.foodprice.repository.UserRepository;
import com.foodprice.repository.user.UserAdminDao;
import com.foodprice.util.JsonUtils;
import com.foodprice.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String PASSWORD_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$";

    private final UserRepository userRepository;
    private final UserAdminDao userAdminDao;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserResponse> getAllUsers(String role, Boolean active, String search, Pageable pageable) {
        return userAdminDao.findFiltered(role, active, search, pageable).map(UserAdminMapper::toResponse);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(Long id) {
        return UserAdminMapper.toResponse(findUserOrThrow(id));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UserCreateResult createUser(UserRequest request, String ipAddress) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new AuthException("Email already registered", "EMAIL_ALREADY_EXISTS");
        }
        validateRole(request.role());

        String temporaryPassword = generateTemporaryPassword();
        User user = new User();
        applyRequest(user, request);
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));

        User saved = userRepository.save(user);
        Long adminId = SecurityUtils.getCurrentUserId();
        auditLogService.log(
                adminId,
                "USER_CREATED",
                "users",
                saved.getId(),
                JsonUtils.toJson(Map.of("email", saved.getEmail(), "role", saved.getRole().name())),
                ipAddress
        );
        return new UserCreateResult(UserAdminMapper.toResponse(saved), temporaryPassword);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateUser(Long id, UserRequest request, String ipAddress) {
        User user = findUserOrThrow(id);
        validateRole(request.role());

        if (!user.getEmail().equalsIgnoreCase(request.email())
                && userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new AuthException("Email already registered", "EMAIL_ALREADY_EXISTS");
        }

        applyRequest(user, request);
        user.setEmail(request.email().trim().toLowerCase());
        User saved = userRepository.save(user);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "USER_UPDATED",
                "users",
                saved.getId(),
                JsonUtils.toJson(Map.of("email", saved.getEmail())),
                ipAddress
        );
        return UserAdminMapper.toResponse(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivateUser(Long id, String ipAddress) {
        User user = findUserOrThrow(id);
        user.setActive(false);
        userRepository.save(user);
        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "USER_DEACTIVATED",
                "users",
                user.getId(),
                null,
                ipAddress
        );
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public void changePassword(Long userId, ChangePasswordRequest request, String ipAddress) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(userId)) {
            throw new AuthException("Cannot change password for another user", "FORBIDDEN");
        }

        User user = findUserOrThrow(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new AuthException("Current password is incorrect", "INVALID_CURRENT_PASSWORD");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        auditLogService.log(
                userId,
                "PASSWORD_CHANGED",
                "users",
                userId,
                null,
                ipAddress
        );
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public String resetPassword(Long id, String ipAddress) {
        User user = findUserOrThrow(id);
        String temporaryPassword = generateTemporaryPassword();
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        userRepository.save(user);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "PASSWORD_CHANGED",
                "users",
                user.getId(),
                JsonUtils.toJson(Map.of("resetByAdmin", true)),
                ipAddress
        );
        return temporaryPassword;
    }

    private void applyRequest(User user, UserRequest request) {
        user.setFullName(request.fullName());
        user.setPhone(request.phone());
        user.setRole(request.role());
        user.setActive(request.isActive());
    }

    private void validateRole(UserRole role) {
        if (role == UserRole.VISITOR) {
            throw new AuthException("Cannot assign VISITOR role", "INVALID_ROLE");
        }
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id, "USER_NOT_FOUND"));
    }

    private String generateTemporaryPassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder builder = new StringBuilder(12);
        for (int i = 0; i < 12; i++) {
            builder.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
        }
        return builder.toString();
    }

    public record UserCreateResult(UserResponse user, String temporaryPassword) {
    }
}
