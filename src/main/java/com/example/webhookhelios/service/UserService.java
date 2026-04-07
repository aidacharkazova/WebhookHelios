package com.example.webhookhelios.service;

import com.example.webhookhelios.model.User;
import com.example.webhookhelios.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WebhookService webhookService;

    public UserService(UserRepository userRepository, WebhookService webhookService) {
        this.userRepository = userRepository;
        this.webhookService = webhookService;
    }

    public User createUser(String username, String email) {
        User newUser = new User(username, email);
        User savedUser = userRepository.save(newUser);

        webhookService.sendUserCreatedWebhook(savedUser);

        return savedUser;
    }
}
