package com.example.webhookhelios.repository;

import com.example.webhookhelios.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
