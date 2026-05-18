// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/RefreshTokenService.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Gestion des refresh tokens en base (création, révocation)
// ============================================================
package com.foodprice.service;

import com.foodprice.entity.RefreshToken;
import com.foodprice.entity.User;
import com.foodprice.exception.InvalidTokenException;
import com.foodprice.exception.TokenExpiredException;
import com.foodprice.repository.RefreshTokenRepository;
import com.foodprice.repository.UserRepository;
import com.foodprice.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidTokenException("User not found"));

        String tokenValue = jwtTokenProvider.generateRefreshToken(user.getEmail());
        Instant expiresAt = jwtTokenProvider.getExpirationFromToken(tokenValue).toInstant();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(tokenValue);
        refreshToken.setExpiresAt(expiresAt);
        refreshToken.setRevoked(false);

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional(readOnly = true)
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (Boolean.TRUE.equals(token.getRevoked())) {
            throw new InvalidTokenException("Refresh token has been revoked");
        }
        if (token.getExpiresAt().isBefore(Instant.now())) {
            throw new TokenExpiredException("Refresh token has expired");
        }
        return token;
    }

    @Transactional
    public void revokeAllUserTokens(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.revokeByToken(token);
    }

    @Transactional(readOnly = true)
    public RefreshToken findByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Refresh token not found"));
    }
}
