// ============================================================
// Fichier : backend/src/main/java/com/foodprice/config/PartnerApiKeyBootstrap.java
// Étape   : P0 – Sécurité partenaire
// Rôle    : Fusion PARTNER_API_KEY env + fail-fast prod si aucune clé
// ============================================================
package com.foodprice.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PartnerApiKeyBootstrap implements ApplicationRunner {

    private final PartnerApiProperties partnerApiProperties;
    private final Environment environment;

    @Override
    public void run(ApplicationArguments args) {
        List<String> keys = partnerApiProperties.getApiKeys();
        keys.removeIf(k -> k == null || k.isBlank());

        String fromEnv = environment.getProperty("PARTNER_API_KEY");
        if (fromEnv != null && !fromEnv.isBlank()) {
            String trimmed = fromEnv.trim();
            if (keys.stream().noneMatch(trimmed::equals)) {
                keys.add(trimmed);
            }
        }

        boolean prod = Arrays.asList(environment.getActiveProfiles()).contains("prod");
        if (prod && keys.isEmpty()) {
            throw new IllegalStateException(
                    "Production requires at least one partner API key "
                            + "(PARTNER_API_KEY or app.partner.api-keys). "
                            + "Table partner_api_clients is not wired in P0."
            );
        }

        if (keys.isEmpty()) {
            log.warn("No partner API keys configured; /api/v1/partner/** will reject all requests");
        } else {
            log.info("Partner API keys loaded: {} key(s)", keys.size());
        }
    }
}
