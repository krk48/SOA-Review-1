package com.resolvenow.config;

import com.resolvenow.entity.Role;
import com.resolvenow.entity.User;
import com.resolvenow.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Checking sample users initialization for ResolveNow...");

        createSampleUserIfNotExists(
                "System Administrator",
                "admin@resolvenow.com",
                "Admin@123",
                Role.ADMIN
        );

        createSampleUserIfNotExists(
                "Support Staff Specialist",
                "staff@resolvenow.com",
                "Staff@123",
                Role.STAFF
        );

        createSampleUserIfNotExists(
                "Enterprise Customer",
                "customer@resolvenow.com",
                "Customer@123",
                Role.CUSTOMER
        );

        logger.info("Sample users initialization completed.");
    }

    private void createSampleUserIfNotExists(String name, String email, String rawPassword, Role role) {
        if (!userRepository.existsByEmail(email)) {
            User user = new User(
                    name,
                    email,
                    passwordEncoder.encode(rawPassword),
                    role
            );
            userRepository.save(user);
            logger.info("Created sample user: [{}] - Role: [{}] - Default Password: [{}]", email, role, rawPassword);
        } else {
            logger.info("User already exists: [{}]", email);
        }
    }
}
