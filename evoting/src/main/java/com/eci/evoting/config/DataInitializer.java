package com.eci.evoting.config;

import com.eci.evoting.model.User;
import com.eci.evoting.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default ECI admin if not exists
        if (!userRepository.existsByUserId("ECI-ADMIN")) {
            User admin = User.builder()
                    .userId("ECI-ADMIN")
                    .fullName("Election Commission of India")
                    .email("admin@eci.gov.in")
                    .phone("1800-111-950")
                    .password(passwordEncoder.encode("Admin@1234"))
                    .role(User.Role.ADMIN)
                    .status(User.AccountStatus.ACTIVE)
                    .build();
            userRepository.save(admin);
            log.info("==============================================");
            log.info("Default ECI Admin created:");
            log.info("  User ID  : ECI-ADMIN");
            log.info("  Password : Admin@1234");
            log.info("  Email    : admin@eci.gov.in");
            log.info("==============================================");
        }
    }
}
