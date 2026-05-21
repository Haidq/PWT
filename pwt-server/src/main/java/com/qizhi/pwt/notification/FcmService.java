package com.qizhi.pwt.notification;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.*;
import com.qizhi.pwt.notification.model.FcmToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

@Service
public class FcmService {

    private static final Logger log = LoggerFactory.getLogger(FcmService.class);

    @Value("${fcm.service-account-key-path:}")
    private String serviceAccountKeyPath;

    private boolean enabled = false;

    private final FcmTokenRepository fcmTokenRepository;

    public FcmService(FcmTokenRepository fcmTokenRepository) {
        this.fcmTokenRepository = fcmTokenRepository;
    }

    @PostConstruct
    public void init() {
        if (serviceAccountKeyPath == null || serviceAccountKeyPath.isBlank()) {
            log.warn("FCM service account key not configured — running in dry-run mode");
            return;
        }
        try {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(new FileInputStream(serviceAccountKeyPath)))
                    .build();
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
            enabled = true;
            log.info("Firebase app initialized successfully");
        } catch (Exception e) {
            log.warn("Failed to initialize Firebase: {}. Running in dry-run mode.", e.getMessage());
        }
    }

    public void sendNotification(Long userId, String title, String body, String deepLink, List<String> tokens) {
        if (!enabled || tokens == null || tokens.isEmpty()) {
            log.info("DRY-RUN: Would send notification to user {}: {} — {}", userId, title, body);
            return;
        }

        AndroidConfig androidConfig = AndroidConfig.builder()
                .setPriority(AndroidConfig.Priority.HIGH)
                .putData("deep_link", deepLink)
                .build();

        MulticastMessage message = MulticastMessage.builder()
                .setAndroidConfig(androidConfig)
                .putData("title", title)
                .putData("body", body)
                .putData("deep_link", deepLink)
                .addAllTokens(tokens)
                .build();

        try {
            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            log.info("Sent FCM to user {}: {} success, {} failure",
                    userId, response.getSuccessCount(), response.getFailureCount());

            if (response.getFailureCount() > 0) {
                for (SendResponse r : response.getResponses()) {
                    if (!r.isSuccessful() && r.getException() != null) {
                        log.warn("FCM send failed: {}", r.getException().getMessage());
                    }
                }
            }
        } catch (FirebaseMessagingException e) {
            log.error("FCM send failed for user {}: {}", userId, e.getMessage());
        }
    }

    @Transactional
    public void registerToken(Long userId, String token, String deviceName) {
        fcmTokenRepository.findByToken(token).ifPresentOrElse(
                existing -> {
                    if (!existing.getUser().getId().equals(userId)) {
                        var ref = new com.qizhi.pwt.user.model.User();
                        ref.setId(userId);
                        existing.setUser(ref);
                    }
                    if (deviceName != null) {
                        existing.setDeviceName(deviceName);
                    }
                    fcmTokenRepository.save(existing);
                    log.debug("Updated FCM token for user {}", userId);
                },
                () -> {
                    var user = new com.qizhi.pwt.user.model.User();
                    user.setId(userId);
                    FcmToken newToken = new FcmToken(user, token, deviceName);
                    fcmTokenRepository.save(newToken);
                    log.debug("Registered new FCM token for user {}", userId);
                }
        );
    }
}
