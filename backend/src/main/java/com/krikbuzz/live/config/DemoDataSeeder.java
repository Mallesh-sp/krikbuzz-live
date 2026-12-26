package com.krikbuzz.live.config;

import com.krikbuzz.live.model.Role;
import com.krikbuzz.live.model.User;
import com.krikbuzz.live.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.user.username}")
    private String demoUserUsername;
    @Value("${app.demo.user.email}")
    private String demoUserEmail;
    @Value("${app.demo.user.password}")
    private String demoUserPassword;

    @Value("${app.demo.admin.username}")
    private String demoAdminUsername;
    @Value("${app.demo.admin.email}")
    private String demoAdminEmail;
    @Value("${app.demo.admin.password}")
    private String demoAdminPassword;

    public DemoDataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAccount(demoUserUsername, demoUserEmail, demoUserPassword, Role.USER);
        seedAccount(demoAdminUsername, demoAdminEmail, demoAdminPassword, Role.ADMIN);
    }

    private void seedAccount(String username, String email, String rawPassword, Role role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User(username, email.toLowerCase(), passwordEncoder.encode(rawPassword), role);
        userRepository.save(user);
        log.info("Seeded demo {} account: {}", role, email);
    }
}
