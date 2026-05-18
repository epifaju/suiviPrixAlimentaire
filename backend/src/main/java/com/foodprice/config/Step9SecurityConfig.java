// ============================================================
// Fichier : backend/src/main/java/com/foodprice/config/Step9SecurityConfig.java
// Étape   : 9 – Panier & alertes — clé VAPID publique sans auth
// ============================================================
package com.foodprice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class Step9SecurityConfig {

    @Bean
    @Order(0)
    SecurityFilterChain pushVapidPublicChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/v1/push/vapid-key")
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
