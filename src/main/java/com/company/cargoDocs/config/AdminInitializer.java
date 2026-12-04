package com.company.cargoDocs.config;

import com.company.cargoDocs.models.User;
import com.company.cargoDocs.models.enums.Role;
import com.company.cargoDocs.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${BOOTSTRAP_ADMIN_NAME}")
    private String adminName;

    @Value("${BOOTSTRAP_ADMIN_EMAIL}")
    private String adminEmail;

    @Value("${BOOTSTRAP_ADMIN_PASSWORD}")
    private String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }

        User admin = new User(
                adminName,
                adminEmail,
                passwordEncoder.encode(adminPassword)
        );

        admin.onUpdateRole(Role.ADMIN);

        userRepository.save(admin);

        System.out.println("Administrador inicial criado com sucesso!");
    }
}
