// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/AuthService.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Logique d'authentification (login, refresh, logout, register)
// ============================================================
package com.foodprice.service;

import com.foodprice.config.JwtConfig;
import com.foodprice.dto.auth.AuthResponse;
import com.foodprice.dto.auth.LoginRequest;
import com.foodprice.dto.auth.RegisterRequest;
import com.foodprice.dto.auth.UserSummaryDto;
import com.foodprice.entity.RefreshToken;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.AuthException;
import com.foodprice.exception.InvalidTokenException;
import com.foodprice.repository.UserRepository;
import com.foodprice.security.JwtTokenProvider;
import com.foodprice.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtConfig jwtConfig;
    private final RefreshTokenService refreshTokenService;
    private final AuditLogService auditLogService;

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );

            SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
            User user = securityUser.getUser();
            user.setLastLogin(Instant.now());
            userRepository.save(user);

            AuthResponse response = buildAuthResponse(securityUser);

            auditLogService.log(
                    user.getId(),
                    "LOGIN_SUCCESS",
                    "users",
                    user.getId(),
                    "{\"email\":\"" + user.getEmail() + "\"}",
                    ipAddress
            );

            return response;
        } catch (BadCredentialsException ex) {
            userRepository.findByEmailIgnoreCase(request.email()).ifPresent(user ->
                    auditLogService.log(
                            user.getId(),
                            "LOGIN_FAILURE",
                            "users",
                            user.getId(),
                            "{\"email\":\"" + request.email() + "\"}",
                            ipAddress
                    )
            );
            throw new AuthException("Invalid email or password", "INVALID_CREDENTIALS");
        }
    }

    @Transactional
    public AuthResponse refreshToken(String refreshTokenValue) {
        if (!jwtTokenProvider.validateToken(refreshTokenValue) || !jwtTokenProvider.isRefreshToken(refreshTokenValue)) {
            throw new InvalidTokenException("Invalid refresh token");
        }

        RefreshToken storedToken = refreshTokenService.findByToken(refreshTokenValue);
        refreshTokenService.verifyExpiration(storedToken);

        User user = storedToken.getUser();
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new AuthException("User account is disabled", "ACCOUNT_DISABLED");
        }

        refreshTokenService.revokeToken(refreshTokenValue);

        SecurityUser securityUser = new SecurityUser(user);
        return buildAuthResponse(securityUser);
    }

    @Transactional
    public void logout(String refreshTokenValue, String ipAddress) {
        Long userId = resolveCurrentUserId();

        if (refreshTokenValue != null && !refreshTokenValue.isBlank()) {
            refreshTokenService.findByToken(refreshTokenValue);
            refreshTokenService.revokeToken(refreshTokenValue);
        } else if (userId != null) {
            refreshTokenService.revokeAllUserTokens(userId);
        }

        auditLogService.log(userId, "LOGOUT", "users", userId, null, ipAddress);
    }

    @Transactional
    public UserSummaryDto register(RegisterRequest request, String ipAddress) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new AuthException("Email already registered", "EMAIL_ALREADY_EXISTS");
        }

        UserRole role = request.role() != null ? request.role() : UserRole.USER;
        if (role == UserRole.VISITOR) {
            throw new AuthException("Cannot register users with VISITOR role", "INVALID_ROLE");
        }

        User user = new User();
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setPhone(request.phone());
        user.setRole(role);
        user.setActive(true);

        User saved = userRepository.save(user);

        Long adminId = resolveCurrentUserId();
        auditLogService.log(
                adminId,
                "REGISTER",
                "users",
                saved.getId(),
                "{\"email\":\"" + saved.getEmail() + "\",\"role\":\"" + saved.getRole().name() + "\"}",
                ipAddress
        );

        return toUserSummary(saved);
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getCurrentUser() {
        SecurityUser securityUser = getCurrentSecurityUser();
        return toUserSummary(securityUser.getUser());
    }

    private AuthResponse buildAuthResponse(SecurityUser securityUser) {
        String accessToken = jwtTokenProvider.generateAccessToken(securityUser);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(securityUser.getUser().getId());

        return new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                jwtConfig.accessExpiration(),
                toUserSummary(securityUser.getUser())
        );
    }

    private SecurityUser getCurrentSecurityUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof SecurityUser securityUser)) {
            throw new AuthException("User is not authenticated", "NOT_AUTHENTICATED");
        }
        return securityUser;
    }

    private Long resolveCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SecurityUser securityUser) {
            return securityUser.getUser().getId();
        }
        return null;
    }

    private UserSummaryDto toUserSummary(User user) {
        return new UserSummaryDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getPhone(),
                Boolean.TRUE.equals(user.getActive())
        );
    }
}
