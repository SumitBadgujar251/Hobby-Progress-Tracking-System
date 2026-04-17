package com.hobbytracker.repository;

import com.hobbytracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for User entity.
 * Provides standard CRUD operations via Spring Data JPA.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // No custom queries needed — we always use id = 1 for the default user
}
