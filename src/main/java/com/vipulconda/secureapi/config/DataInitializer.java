package com.vipulconda.secureapi.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.vipulconda.secureapi.user.Role;
import com.vipulconda.secureapi.user.User;
import com.vipulconda.secureapi.user.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("admin@demo.local")) {
                userRepository.save(new User(
                        "admin@demo.local",
                        passwordEncoder.encode("Admin123!"),
                        Role.ADMIN));
            }
            if (!userRepository.existsByEmail("user@demo.local")) {
                userRepository.save(new User(
                        "user@demo.local",
                        passwordEncoder.encode("User123!"),
                        Role.USER));
            }
        };
    }
}
