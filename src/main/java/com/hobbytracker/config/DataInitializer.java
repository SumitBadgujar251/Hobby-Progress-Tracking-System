package com.hobbytracker.config;

import com.hobbytracker.model.User;
import com.hobbytracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataInitializer — runs on application startup.
 * Seeds the default user (id = 1) if not already present in the database.
 * No authentication — single user system.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    @Autowired
    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        // Create default user if none exists
        if (userRepository.count() == 0) {
            User defaultUser = new User("Alex Johnson", "alex@hobbytracker.com");
            defaultUser.setBio("Passionate about learning new skills and tracking my hobby journey!");
            userRepository.save(defaultUser);
            System.out.println("✅ Default user created: " + defaultUser.getName());
        } else {
            System.out.println("✅ Default user already exists. Skipping seed.");
        }
    }
}
