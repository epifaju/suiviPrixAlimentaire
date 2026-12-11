// ============================================================
// Fichier : backend/src/main/java/com/foodprice/config/RateLimitConfig.java
// Étape   : 3 – Auth & Sécurité / P1 signup
// Rôle    : Rate limiting Bucket4j sur /api/v1/** (login 30/min, signup 10/min)
// ============================================================
package com.foodprice.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class RateLimitConfig {

    private static final String API_PREFIX = "/api/v1/";
    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String SIGNUP_PATH = "/api/v1/auth/signup";

    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilterRegistration() {
        FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RateLimitFilter());
        registration.addUrlPatterns("/api/v1/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    static class RateLimitFilter extends OncePerRequestFilter {

        private final Map<String, Bucket> publicBuckets = new ConcurrentHashMap<>();
        private final Map<String, Bucket> loginBuckets = new ConcurrentHashMap<>();
        private final Map<String, Bucket> signupBuckets = new ConcurrentHashMap<>();

        private final Bandwidth publicBandwidth = Bandwidth.builder()
                .capacity(100)
                .refillGreedy(100, Duration.ofMinutes(1))
                .build();

        private final Bandwidth loginBandwidth = Bandwidth.builder()
                .capacity(30)
                .refillGreedy(30, Duration.ofMinutes(1))
                .build();

        private final Bandwidth signupBandwidth = Bandwidth.builder()
                .capacity(10)
                .refillGreedy(10, Duration.ofMinutes(1))
                .build();

        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) {
            String path = request.getRequestURI();
            return path == null || !path.startsWith(API_PREFIX);
        }

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain
        ) throws ServletException, IOException {
            String clientKey = resolveClientKey(request);
            boolean isPost = "POST".equalsIgnoreCase(request.getMethod());
            String path = request.getRequestURI();

            Bucket bucket;
            if (isPost && LOGIN_PATH.equals(path)) {
                bucket = loginBuckets.computeIfAbsent(
                        clientKey, key -> Bucket.builder().addLimit(loginBandwidth).build());
            } else if (isPost && SIGNUP_PATH.equals(path)) {
                bucket = signupBuckets.computeIfAbsent(
                        clientKey, key -> Bucket.builder().addLimit(signupBandwidth).build());
            } else {
                bucket = publicBuckets.computeIfAbsent(
                        clientKey, key -> Bucket.builder().addLimit(publicBandwidth).build());
            }

            ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
            if (!probe.isConsumed()) {
                long waitSeconds = Math.max(1, probe.getNanosToWaitForRefill() / 1_000_000_000);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setHeader("Retry-After", String.valueOf(waitSeconds));
                response.getWriter().write(
                        "{\"success\":false,\"message\":\"Too many requests\",\"code\":\"RATE_LIMIT_EXCEEDED\"}"
                );
                return;
            }

            filterChain.doFilter(request, response);
        }

        private String resolveClientKey(HttpServletRequest request) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
    }
}
