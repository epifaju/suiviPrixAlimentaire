// ============================================================
// Fichier : backend/src/test/java/com/foodprice/FoodPriceApplicationTests.java
// Étape   : 1 – Initialisation projet
// Rôle    : Test de chargement du contexte Spring Boot
// ============================================================
package com.foodprice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class FoodPriceApplicationTests {

    @Test
    void contextLoads() {
    }
}
