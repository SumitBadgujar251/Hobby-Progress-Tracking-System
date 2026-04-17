package com.hobbytracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Hobby Progress Tracking System — Spring Boot Application Entry Point.
 *
 * Architecture:
 *   Controller → Service → Repository → JPA Entity → MySQL
 *
 * No authentication. Single default user (id = 1).
 * Access the app at: http://localhost:8080
 */
@SpringBootApplication
public class HobbyTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(HobbyTrackerApplication.class, args);
        System.out.println("\n==========================================");
        System.out.println("  Hobby Progress Tracking System Started!");
        System.out.println("  URL: http://localhost:8080");
        System.out.println("==========================================\n");
    }
}
