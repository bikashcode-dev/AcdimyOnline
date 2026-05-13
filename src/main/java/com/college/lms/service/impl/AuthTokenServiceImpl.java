package com.college.lms.service.impl;

import com.college.lms.entity.User;
import com.college.lms.service.AuthTokenService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthTokenServiceImpl implements AuthTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${app.auth.token-secret:}")
    private String configuredSecret;

    private byte[] signingSecret;

    @PostConstruct
    void init() {
        if (configuredSecret != null && !configuredSecret.isBlank()) {
            signingSecret = configuredSecret.getBytes(StandardCharsets.UTF_8);
            return;
        }

        signingSecret = new byte[32];
        SECURE_RANDOM.nextBytes(signingSecret);
    }

    @Override
    public String issueToken(User user) {
        long issuedAt = Instant.now().getEpochSecond();
        String payload = user.getId() + ":" + user.getEmail() + ":" + user.getRole() + ":" + issuedAt;
        String encodedPayload = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encodedPayload + "." + sign(encodedPayload);
    }

    private String sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingSecret, "HmacSHA256"));
            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not issue auth token", exception);
        }
    }
}
