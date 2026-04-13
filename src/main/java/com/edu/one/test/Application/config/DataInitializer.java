package com.edu.one.test.Application.config;

import com.edu.one.test.Domain.entities.Role;
import com.edu.one.test.Domain.enums.RoleName;
import com.edu.one.test.External.repositories.RoleRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize roles if they don't exist
        if (roleRepository.count() == 0) {
            log.info("Initializing roles...");

            Role userRole = new Role();
            userRole.setName(RoleName.ROLE_USER);
            userRole.setDescription("Regular user with basic permissions");
            roleRepository.save(userRole);

            Role adminRole = new Role();
            adminRole.setName(RoleName.ROLE_ADMIN);
            adminRole.setDescription("Administrator with full permissions");
            roleRepository.save(adminRole);

            Role moderatorRole = new Role();
            moderatorRole.setName(RoleName.ROLE_MODERATOR);
            moderatorRole.setDescription("Moderator with content management permissions");
            roleRepository.save(moderatorRole);

            log.info("Roles initialized successfully!");
        }
    }
}
