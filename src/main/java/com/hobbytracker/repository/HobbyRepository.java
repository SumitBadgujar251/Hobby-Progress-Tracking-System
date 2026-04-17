package com.hobbytracker.repository;

import com.hobbytracker.model.Hobby;
import com.hobbytracker.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Hobby entity.
 * Supports search, filter by category, and pagination.
 */
@Repository
public interface HobbyRepository extends JpaRepository<Hobby, Long> {

    /** Find all hobbies belonging to a specific user. */
    List<Hobby> findByUser(User user);

    /** Find hobbies by user with pagination. */
    Page<Hobby> findByUser(User user, Pageable pageable);

    /** Search hobbies by name or category (case-insensitive) with pagination. */
    @Query("SELECT h FROM Hobby h WHERE h.user = :user AND " +
           "(LOWER(h.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(h.category) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(h.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Hobby> searchByUser(@Param("user") User user,
                              @Param("query") String query,
                              Pageable pageable);

    /** Count hobbies for a given user. */
    long countByUser(User user);

    /** Find all distinct categories for a user's hobbies. */
    @Query("SELECT DISTINCT h.category FROM Hobby h WHERE h.user = :user AND h.category IS NOT NULL")
    List<String> findDistinctCategoriesByUser(@Param("user") User user);

    /** Filter hobbies by category. */
    Page<Hobby> findByUserAndCategory(User user, String category, Pageable pageable);
}
