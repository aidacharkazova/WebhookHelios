package com.example.webhookhelios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class WebhookHeliosApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebhookHeliosApplication.class, args);
    }

}
