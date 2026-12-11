// ============================================================
// Fichier : backend/src/main/java/com/foodprice/security/PartnerApiKeyFilter.java
// Étape   : P0 – Sécurité partenaire
// Rôle    : Authentification X-API-Key (comparaison temps-constant)
// ============================================================
package com.foodprice.security;

import com.foodprice.config.PartnerApiProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PartnerApiKeyFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-API-Key";

    private final PartnerApiProperties partnerApiProperties;

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/v1/partner/");
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String key = request.getHeader(HEADER);
        if (key == null || key.isBlank()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"Missing X-API-Key\",\"code\":\"PARTNER_UNAUTHORIZED\"}");
            return;
        }

        if (!matchesAnyConfiguredKey(key.trim())) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"Invalid API key\",\"code\":\"PARTNER_UNAUTHORIZED\"}");
            return;
        }

        var auth = new UsernamePasswordAuthenticationToken(
                "partner-api",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ANALYST"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        filterChain.doFilter(request, response);
    }

    /**
     * Compare against every configured key without short-circuiting on a match,
     * using {@link MessageDigest#isEqual} for constant-time byte comparison.
     */
    private boolean matchesAnyConfiguredKey(String provided) {
        byte[] providedBytes = provided.getBytes(StandardCharsets.UTF_8);
        boolean matched = false;
        for (String configured : partnerApiProperties.getApiKeys()) {
            if (configured == null || configured.isBlank()) {
                continue;
            }
            byte[] candidate = configured.getBytes(StandardCharsets.UTF_8);
            if (providedBytes.length == candidate.length
                    && MessageDigest.isEqual(providedBytes, candidate)) {
                matched = true;
            }
        }
        return matched;
    }
}
