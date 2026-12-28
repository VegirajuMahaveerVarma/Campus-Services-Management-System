package com.campus.config;

import com.campus.entity.Role;
import com.campus.entity.User;
import com.campus.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!prod")
public class AdminSeeder {
    @Bean
    CommandLineRunner seedAdmin(
            UserRepository repo,
            PasswordEncoder encoder,
            @Value("${app.admin.email:admin@campus.local}") String email,
            @Value("${app.admin.password:Admin@12345}") String password
    ) {
        return args -> {
            if (repo.findByEmail(email).isEmpty()) {
                repo.save(User.builder()
                        .email(email.trim().toLowerCase())
                        .password(encoder.encode(password))
                        .role(Role.ADMIN)
                        .enabled(true)
                        .build());
            }
        };
    }
}
