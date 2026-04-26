package com.example.movies.moviemanagement.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.movies.moviemanagement.entity.Role;
import com.example.movies.moviemanagement.entity.User;
import com.example.movies.moviemanagement.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Keep demo credentials predictable even with persistent DB.
            upsertUser(userRepository, passwordEncoder, "admin", "admin@cinevault.local", "admin123", Role.ADMIN);
            upsertUser(userRepository, passwordEncoder, "demo", "demo@cinevault.local", "demo123", Role.USER);
        };
    }

    private void upsertUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            String username,
            String email,
            String rawPassword,
            Role role) {
        User user = userRepository.findByUsername(username).orElseGet(User::new);
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(rawPassword));
        userRepository.save(user);
    }
}
