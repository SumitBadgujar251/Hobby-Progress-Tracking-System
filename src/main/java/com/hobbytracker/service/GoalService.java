package com.hobbytracker.service;

import com.hobbytracker.model.Goal;
import com.hobbytracker.model.Hobby;
import com.hobbytracker.repository.GoalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for Goal business logic.
 * Handles CRUD operations, status toggling, and goal statistics.
 */
@Service
@Transactional
public class GoalService {

    private final GoalRepository goalRepository;

    @Autowired
    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    // ─── CRUD Operations ──────────────────────────────────────────────────────

    /** Save a new or updated goal. */
    public Goal save(Goal goal) {
        return goalRepository.save(goal);
    }

    /** Find a goal by ID. */
    public Optional<Goal> findById(Long id) {
        return goalRepository.findById(id);
    }

    /** Delete a goal by ID. */
    public void deleteById(Long id) {
        goalRepository.deleteById(id);
    }

    // ─── Listing ──────────────────────────────────────────────────────────────

    /** Find all goals for a specific hobby. */
    @Transactional(readOnly = true)
    public List<Goal> findByHobby(Hobby hobby) {
        return goalRepository.findByHobby(hobby);
    }

    /** Paginated goals for a user across all hobbies. */
    @Transactional(readOnly = true)
    public Page<Goal> findAllByUserId(Long userId, Pageable pageable) {
        return goalRepository.findAllByUserId(userId, pageable);
    }

    // ─── Business Logic ───────────────────────────────────────────────────────

    /**
     * Toggle goal status between PENDING and COMPLETED.
     * Returns the saved goal with updated status.
     */
    public Goal toggleStatus(Long id) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found: " + id));
        goal.toggleStatus();
        return goalRepository.save(goal);
    }

    /** Count active (PENDING) goals for a user. */
    @Transactional(readOnly = true)
    public long countActiveGoals(Long userId) {
        return goalRepository.countActiveGoalsByUserId(userId);
    }

    /** Count completed goals for a user. */
    @Transactional(readOnly = true)
    public long countCompletedGoals(Long userId) {
        return goalRepository.countCompletedGoalsByUserId(userId);
    }

    /** Count total goals for a user. */
    @Transactional(readOnly = true)
    public long countTotalGoals(Long userId) {
        return goalRepository.countByUserId(userId);
    }

    /**
     * Calculate completion percentage for a user's goals.
     * Returns 0 if no goals exist.
     */
    @Transactional(readOnly = true)
    public int getCompletionPercentage(Long userId) {
        long total = countTotalGoals(userId);
        if (total == 0) return 0;
        long completed = countCompletedGoals(userId);
        return (int) Math.round((completed * 100.0) / total);
    }
}
