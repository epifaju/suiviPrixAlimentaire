package com.foodprice.config;

import nl.martijndwars.webpush.PushService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import static org.mockito.Mockito.mock;

@AutoConfiguration
@Profile("test")
public class TestWebPushConfig {

    @Bean
    PushService pushService() {
        return mock(PushService.class);
    }

    @Bean
    WebPushConfig.VapidProperties vapidProperties() {
        return new WebPushConfig.VapidProperties("", "");
    }
}
