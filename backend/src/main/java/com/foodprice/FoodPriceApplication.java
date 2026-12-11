// ============================================================
// Fichier : backend/src/main/java/com/foodprice/FoodPriceApplication.java
// Étape   : 1 – Initialisation projet
// Rôle    : Point d'entrée Spring Boot
// ============================================================
package com.foodprice;

import com.foodprice.config.JwtConfig;
import com.foodprice.config.PartnerApiProperties;
import com.foodprice.config.UploadProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties({JwtConfig.class, PartnerApiProperties.class, UploadProperties.class})
public class FoodPriceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodPriceApplication.class, args);
    }
}
