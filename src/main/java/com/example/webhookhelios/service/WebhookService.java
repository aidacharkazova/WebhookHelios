package com.example.webhookhelios.service;

import com.example.webhookhelios.model.User;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Service
public class WebhookService {

    private final WebClient webClient;
    private final String webhookUrl;
    private final String webhookSecret;
    private final ObjectMapper objectMapper;

    public WebhookService(WebClient webClient,
                          ObjectMapper objectMapper,
                          @Value("${webhook.url}") String webhookUrl,
                          @Value("${webhook.secret}") String webhookSecret) {
        this.webClient = webClient;
        this.objectMapper = objectMapper;
        this.webhookUrl = webhookUrl;
        this.webhookSecret = webhookSecret;
    }

    public void sendUserCreatedWebhook(User user) {
        try {
            String payload = objectMapper.writeValueAsString(user);
            String signature = generateSignature(payload);

            webClient.post()
                    .uri(webhookUrl + "/api/webhooks/user-created")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Webhook-Signature", signature)
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnSuccess(response -> System.out.println("Webhook uğurla göndərildi: " + user.getUsername()))
                    .doOnError(error -> System.err.println("Webhook göndərilərkən xəta baş verdi: " + error.getMessage()))
                    .subscribe();
        } catch (Exception e) {
            System.err.println("Webhook hazırlanarkən xəta: " + e.getMessage());
        }
    }

    private String generateSignature(String payload) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return "sha256=" + HexFormat.of().formatHex(hash);
    }
    
}
