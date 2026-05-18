// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/WebPushService.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.service;

import com.foodprice.config.WebPushConfig.VapidProperties;
import com.foodprice.dto.push.PushSubscriptionRequest;
import com.foodprice.entity.PushSubscription;
import com.foodprice.entity.User;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.repository.PushSubscriptionRepository;
import com.foodprice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import nl.martijndwars.webpush.Subscription;
import org.apache.http.HttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebPushService {

    private final PushSubscriptionRepository pushSubscriptionRepository;
    private final UserRepository userRepository;
    private final PushService pushService;
    private final VapidProperties vapidProperties;

    @Transactional
    public void subscribe(Long userId, PushSubscriptionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Optional<PushSubscription> existing = pushSubscriptionRepository.findByEndpoint(request.endpoint());
        PushSubscription subscription = existing.orElseGet(PushSubscription::new);
        subscription.setUser(user);
        subscription.setEndpoint(request.endpoint());
        subscription.setP256dhKey(request.p256dhKey());
        subscription.setAuthKey(request.authKey());
        subscription.setUserAgent(request.userAgent());
        pushSubscriptionRepository.save(subscription);
    }

    @Transactional
    public void unsubscribe(String endpoint) {
        pushSubscriptionRepository.deleteByEndpoint(endpoint);
    }

    public String getPublicKey() {
        return vapidProperties.publicKey();
    }

    public void sendNotification(Long userId, String title, String body, String url) {
        if (!vapidProperties.isConfigured()) {
            log.debug("VAPID keys not configured — skipping push for user {}", userId);
            return;
        }

        List<PushSubscription> subscriptions = pushSubscriptionRepository.findByUserId(userId);
        if (subscriptions.isEmpty()) {
            return;
        }

        String payload = """
                {"title":"%s","body":"%s","url":"%s"}
                """.formatted(escapeJson(title), escapeJson(body), escapeJson(url)).trim();

        for (PushSubscription sub : subscriptions) {
            try {
                Subscription.Keys keys = new Subscription.Keys(sub.getP256dhKey(), sub.getAuthKey());
                Subscription subscription = new Subscription(sub.getEndpoint(), keys);
                Notification notification = new Notification(subscription, payload);
                HttpResponse response = pushService.send(notification);
                int status = response.getStatusLine().getStatusCode();
                if (status >= 400) {
                    log.warn("Push failed for endpoint {} status {}", sub.getEndpoint(), status);
                }
            } catch (Exception ex) {
                log.warn("Push error for user {}: {}", userId, ex.getMessage());
            }
        }
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
