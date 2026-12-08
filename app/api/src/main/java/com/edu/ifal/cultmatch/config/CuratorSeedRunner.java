package com.edu.ifal.cultmatch.config;

import com.edu.ifal.cultmatch.entity.User;
import com.edu.ifal.cultmatch.enums.UserRole;
import com.edu.ifal.cultmatch.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
@Transactional
public class CuratorSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CuratorSeedRunner.class);

    private final CuratorSeedProperties properties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CuratorSeedRunner(CuratorSeedProperties properties,
                             UserRepository userRepository,
                             PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isEnabled()) {
            log.info("Curator seed is disabled");
            return;
        }

        String email = properties.getEmail();
        String password = properties.getPassword();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            log.warn("Curator seed skipped because email or password is missing");
            return;
        }

        email = email.trim();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            log.info("Curator seed skipped: user already exists for email {}", email);
            return;
        }

        User curator = new User(email, passwordEncoder.encode(password), UserRole.CURATOR, null);
        userRepository.save(curator);
        log.info("Curator seed created successfully for email {}", email);
    }
}
