// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/AuthServiceTest.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Tests unitaires AuthService
// ============================================================
package com.foodprice.service;

import com.foodprice.config.JwtConfig;
import com.foodprice.dto.auth.LoginRequest;
import com.foodprice.dto.auth.RegisterRequest;
import com.foodprice.entity.RefreshToken;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.AuthException;
import com.foodprice.exception.InvalidTokenException;
import com.foodprice.exception.TokenExpiredException;
import com.foodprice.repository.UserRepository;
import com.foodprice.security.JwtTokenProvider;
import com.foodprice.security.SecurityUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private JwtConfig jwtConfig;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private AuthService authService;

    private User activeUser;
    private SecurityUser securityUser;

    @BeforeEach
    void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setEmail("admin@foodprice.local");
        activeUser.setPasswordHash("hash");
        activeUser.setFullName("Admin");
        activeUser.setRole(UserRole.ADMIN);
        activeUser.setActive(true);

        securityUser = new SecurityUser(activeUser);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void should_return_tokens_when_login_succeeds() {
        LoginRequest request = new LoginRequest("admin@foodprice.local", "Password123!");
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refresh-token");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(securityUser, null, securityUser.getAuthorities()));
        when(userRepository.save(any(User.class))).thenReturn(activeUser);
        when(jwtTokenProvider.generateAccessToken(securityUser)).thenReturn("access-token");
        when(refreshTokenService.createRefreshToken(1L)).thenReturn(refreshToken);
        when(jwtConfig.accessExpiration()).thenReturn(86_400_000L);

        var response = authService.login(request, "127.0.0.1");

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        verify(auditLogService).log(eq(1L), eq("LOGIN_SUCCESS"), eq("users"), eq(1L), anyString(), eq("127.0.0.1"));
    }

    @Test
    void should_throw_auth_exception_when_login_password_is_wrong() {
        LoginRequest request = new LoginRequest("admin@foodprice.local", "wrong");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));
        when(userRepository.findByEmailIgnoreCase("admin@foodprice.local")).thenReturn(Optional.of(activeUser));

        assertThatThrownBy(() -> authService.login(request, "127.0.0.1"))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("Invalid email or password");

        verify(auditLogService).log(eq(1L), eq("LOGIN_FAILURE"), eq("users"), eq(1L), anyString(), eq("127.0.0.1"));
    }

    @Test
    void should_throw_token_expired_when_refresh_token_is_expired() {
        RefreshToken stored = buildStoredRefreshToken();
        when(jwtTokenProvider.validateToken("expired-refresh")).thenReturn(true);
        when(jwtTokenProvider.isRefreshToken("expired-refresh")).thenReturn(true);
        when(refreshTokenService.findByToken("expired-refresh")).thenReturn(stored);
        when(refreshTokenService.verifyExpiration(stored)).thenThrow(new TokenExpiredException("Refresh token has expired"));

        assertThatThrownBy(() -> authService.refreshToken("expired-refresh"))
                .isInstanceOf(TokenExpiredException.class);
    }

    @Test
    void should_return_new_tokens_when_refresh_is_valid() {
        RefreshToken stored = buildStoredRefreshToken();
        RefreshToken rotated = new RefreshToken();
        rotated.setToken("new-refresh");

        when(jwtTokenProvider.validateToken("valid-refresh")).thenReturn(true);
        when(jwtTokenProvider.isRefreshToken("valid-refresh")).thenReturn(true);
        when(refreshTokenService.findByToken("valid-refresh")).thenReturn(stored);
        when(refreshTokenService.verifyExpiration(stored)).thenReturn(stored);
        when(jwtTokenProvider.generateAccessToken(any(SecurityUser.class))).thenReturn("new-access");
        when(refreshTokenService.createRefreshToken(1L)).thenReturn(rotated);
        when(jwtConfig.accessExpiration()).thenReturn(86_400_000L);

        var response = authService.refreshToken("valid-refresh");

        assertThat(response.accessToken()).isEqualTo("new-access");
        assertThat(response.refreshToken()).isEqualTo("new-refresh");
        verify(refreshTokenService).revokeToken("valid-refresh");
    }

    @Test
    void should_throw_invalid_token_when_refresh_is_revoked() {
        RefreshToken stored = buildStoredRefreshToken();
        stored.setRevoked(true);

        when(jwtTokenProvider.validateToken("revoked-refresh")).thenReturn(true);
        when(jwtTokenProvider.isRefreshToken("revoked-refresh")).thenReturn(true);
        when(refreshTokenService.findByToken("revoked-refresh")).thenReturn(stored);
        when(refreshTokenService.verifyExpiration(stored)).thenThrow(new InvalidTokenException("Refresh token has been revoked"));

        assertThatThrownBy(() -> authService.refreshToken("revoked-refresh"))
                .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    void should_revoke_refresh_token_on_logout() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(securityUser, null, securityUser.getAuthorities())
        );
        RefreshToken stored = buildStoredRefreshToken();
        when(refreshTokenService.findByToken("refresh-to-revoke")).thenReturn(stored);

        authService.logout("refresh-to-revoke", "127.0.0.1");

        verify(refreshTokenService).revokeToken("refresh-to-revoke");
        verify(auditLogService).log(eq(1L), eq("LOGOUT"), eq("users"), eq(1L), eq(null), eq("127.0.0.1"));
    }

    @Test
    void should_register_user_when_admin_is_authenticated() {
        RegisterRequest request = new RegisterRequest(
                "newuser@foodprice.local",
                "Password123!",
                "New User",
                "+258840000099",
                UserRole.USER
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(securityUser, null, securityUser.getAuthorities())
        );

        when(userRepository.existsByEmailIgnoreCase("newuser@foodprice.local")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        var summary = authService.register(request, "127.0.0.1");

        assertThat(summary.email()).isEqualTo("newuser@foodprice.local");
        assertThat(summary.role()).isEqualTo(UserRole.USER);
        verify(auditLogService).log(eq(1L), eq("REGISTER"), eq("users"), eq(10L), anyString(), eq("127.0.0.1"));
    }

    private RefreshToken buildStoredRefreshToken() {
        RefreshToken stored = new RefreshToken();
        stored.setToken("valid-refresh");
        stored.setUser(activeUser);
        stored.setExpiresAt(Instant.now().plusSeconds(3600));
        stored.setRevoked(false);
        return stored;
    }
}
