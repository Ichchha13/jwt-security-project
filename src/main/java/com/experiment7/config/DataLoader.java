package com.experiment7.config;

import com.experiment7.entity.Role;
import com.experiment7.entity.User;
import com.experiment7.repository.RoleRepository;
import com.experiment7.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        System.out.println("\n========== SEEDING DATABASE ==========");

        // Create roles
        Role adminRole = roleRepository.save(new Role("ROLE_ADMIN"));
        Role userRole = roleRepository.save(new Role("ROLE_USER"));
        Role modRole = roleRepository.save(new Role("ROLE_MODERATOR"));

        // Create admin user (has ADMIN + USER roles)
        User admin = new User("admin", passwordEncoder.encode("admin123"), "admin@example.com");
        admin.addRole(adminRole);
        admin.addRole(userRole);
        userRepository.save(admin);

        // Create normal user (has USER role only)
        User user = new User("user", passwordEncoder.encode("user123"), "user@example.com");
        user.addRole(userRole);
        userRepository.save(user);

        // Create moderator (has MODERATOR + USER roles)
        User mod = new User("moderator", passwordEncoder.encode("mod123"), "mod@example.com");
        mod.addRole(modRole);
        mod.addRole(userRole);
        userRepository.save(mod);

        System.out.println("========== DATABASE SEEDED ==========");
        System.out.println("  Test Accounts:");
        System.out.println("  admin     / admin123  (ROLE_ADMIN, ROLE_USER)");
        System.out.println("  user      / user123   (ROLE_USER)");
        System.out.println("  moderator / mod123    (ROLE_MODERATOR, ROLE_USER)");
        System.out.println("======================================\n");
    }
}
