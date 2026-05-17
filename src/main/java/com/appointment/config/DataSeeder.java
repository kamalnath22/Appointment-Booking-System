package com.appointment.config;

import com.appointment.entity.Slot;
import com.appointment.repository.SlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Seeds sample data on startup so you can test immediately.
 * Remove this class in a real production application.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final SlotRepository slotRepository;
    private final com.appointment.repository.UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public DataSeeder(SlotRepository slotRepository, 
                      com.appointment.repository.UserRepository userRepository,
                      org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.slotRepository = slotRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Seed Users
        if (userRepository.count() == 0) {
            com.appointment.entity.User admin = new com.appointment.entity.User();
            admin.setName("Admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setRole(com.appointment.entity.Role.ADMIN);
            
            com.appointment.entity.User user = new com.appointment.entity.User();
            user.setName("Test User");
            user.setEmail("user@example.com");
            user.setPassword(passwordEncoder.encode("password"));
            user.setRole(com.appointment.entity.Role.USER);

            userRepository.save(admin);
            userRepository.save(user);
        }

        // Seed Slots
        if (slotRepository.count() == 0) {
            LocalDateTime base = LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0);
            for (int i = 9; i <= 17; i++) {
                slotRepository.save(new Slot(
                        base.withHour(i),
                        base.withHour(i + 1)
                ));
            }
        }

        log.info("✅ Seeded Admin (admin@example.com) & User (user@example.com) with password 'password'. App is ready!");
    }
}
