package com.krikbuzz.live.config;

import com.krikbuzz.live.model.Role;
import com.krikbuzz.live.model.SimulatorState;
import com.krikbuzz.live.model.User;
import com.krikbuzz.live.repository.SimulatorStateRepository;
import com.krikbuzz.live.repository.UserRepository;
import com.krikbuzz.live.service.SimulatorService;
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
    private final SimulatorStateRepository simulatorStateRepository;
    private final SimulatorService simulatorService;

    @Value("${app.simulator.auto-start:false}")
    private boolean autoStartSimulator;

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

    public DemoDataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                          SimulatorStateRepository simulatorStateRepository, SimulatorService simulatorService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.simulatorStateRepository = simulatorStateRepository;
        this.simulatorService = simulatorService;
    }

    @Override
    public void run(String... args) {
        seedAccount(demoUserUsername, demoUserEmail, demoUserPassword, Role.USER);
        seedAccount(demoAdminUsername, demoAdminEmail, demoAdminPassword, Role.ADMIN);

        // Flyway inserts this row on MySQL; the h2 profile builds its schema from the entities
        if (!simulatorStateRepository.existsById(1)) {
            simulatorStateRepository.save(new SimulatorState());
        }
        if (autoStartSimulator) {
            simulatorService.start();
        }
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
