package com.hobbytracker.repository;

import com.hobbytracker.model.Goal;
import com.hobbytracker.model.Hobby;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Goal entity.
 * Provides queries for CRUD and analytics on goals.
 */
@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {

    /** Find all goals for a specific hobby. */
    List<Goal> findByHobby(Hobby hobby);

    /** Find goals for a hobby with pagination. */
    Page<Goal> findByHobby(Hobby hobby, Pageable pageable);

    /** Find all goals for a user (across all hobbies). */
    @Query("SELECT g FROM Goal g WHERE g.hobby.user.id = :userId")
    Page<Goal> findAllByUserId(@Param("userId") Long userId, Pageable pageable);

    /** Count active (PENDING) goals for a user. */
    @Query("SELECT COUNT(g) FROM Goal g WHERE g.hobby.user.id = :userId AND g.status = 'PENDING'")
    long countActiveGoalsByUserId(@Param("userId") Long userId);

    /** Count completed goals for a user. */
    @Query("SELECT COUNT(g) FROM Goal g WHERE g.hobby.user.id = :userId AND g.status = 'COMPLETED'")
    long countCompletedGoalsByUserId(@Param("userId") Long userId);

    /** Count total goals for a user. */
    @Query("SELECT COUNT(g) FROM Goal g WHERE g.hobby.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

    /** Find all goals for a user filtered by status. */
    @Query("SELECT g FROM Goal g WHERE g.hobby.user.id = :userId AND g.status = :status")
    List<Goal> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);
}
