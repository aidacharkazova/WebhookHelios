package com.example.webhookhelios.controller;

import com.example.webhookhelios.dto.WebhookPayload;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final String webhookSecret;
    private final ObjectMapper objectMapper;

    public WebhookController(@Value("${webhook.secret}") String webhookSecret, ObjectMapper objectMapper) {
        this.webhookSecret = webhookSecret;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/user-created")
    public ResponseEntity<String> handleUserCreatedEvent(
            @RequestHeader("X-Webhook-Signature") String signature,
            @RequestBody String rawBody) throws Exception {

        if (!isValidSignature(rawBody, signature)) {
            log.warn("YANLIŞ SİQNATUR! Webhook rədd edildi.");
            return ResponseEntity.status(401).body("Invalid signature");
        }

        WebhookPayload payload = objectMapper.readValue(rawBody, WebhookPayload.class);

        log.info("YENİ WEBHOOK QƏBUL EDİLDİ! (siqnatur doğrulandı)");
        log.info("Hədəf: Yeni İstifadəçi Yaradıldı");
        log.info("Məlumatlar: {}", payload.toString());

        return ResponseEntity.ok("Webhook successfully received and verified.");
    }

    private boolean isValidSignature(String payload, String signature) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        String expected = "sha256=" + HexFormat.of().formatHex(hash);
        return expected.equals(signature);
    }
}
