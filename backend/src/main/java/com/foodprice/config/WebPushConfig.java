// ============================================================
// Fichier : backend/src/main/java/com/foodprice/config/WebPushConfig.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.config;

import nl.martijndwars.webpush.PushService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;

import java.security.GeneralSecurityException;

@Configuration
@Profile("!test")
@PropertySource("classpath:application-vapid.properties")
public class WebPushConfig {

    @Bean
    PushService pushService(
            @Value("${vapid.public.key:}") String publicKey,
            @Value("${vapid.private.key:}") String privateKey,
            @Value("${vapid.subject:mailto:admin@foodprice.local}") String subject
    ) throws GeneralSecurityException {
        if (publicKey == null || publicKey.isBlank() || privateKey == null || privateKey.isBlank()) {
            return new PushService();
        }
        return new PushService(publicKey, privateKey, subject);
    }

    @Bean
    VapidProperties vapidProperties(
            @Value("${vapid.public.key:}") String publicKey,
            @Value("${vapid.private.key:}") String privateKey
    ) {
        return new VapidProperties(publicKey, privateKey);
    }

    public record VapidProperties(String publicKey, String privateKey) {
        public boolean isConfigured() {
            return publicKey != null && !publicKey.isBlank() && privateKey != null && !privateKey.isBlank();
        }
    }
}
