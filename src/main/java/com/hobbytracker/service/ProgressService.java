package com.hobbytracker.service;

import com.hobbytracker.model.Hobby;
import com.hobbytracker.model.Progress;
import com.hobbytracker.repository.ProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Progress business logic.
 * Handles CRUD, weekly aggregation, and chart data queries.
 */
@Service
@Transactional
public class ProgressService {

    private final ProgressRepository progressRepository;

    @Autowired
    public ProgressService(ProgressRepository progressRepository) {
        this.progressRepository = progressRepository;
    }

    // ─── CRUD Operations ──────────────────────────────────────────────────────

    /**
     * Save a new or updated progress entry.
     */
    public Progress save(Progress progress) {
        return progressRepository.save(progress);
    }

    /**
     * Find a progress entry by ID.
     */
    public Optional<Progress> findById(Long id) {
        return progressRepository.findById(id);
    }

    /**
     * Delete a progress entry by ID.
     */
    public void deleteById(Long id) {
        progressRepository.deleteById(id);
    }

    // ─── Listing ──────────────────────────────────────────────────────────────

    /**
     * Find all progress entries for a hobby, most recent first.
     */
    @Transactional(readOnly = true)
    public List<Progress> findByHobby(Hobby hobby) {
        return progressRepository.findByHobbyOrderByDateDesc(hobby);
    }

    /**
     * Find progress entries for a hobby with pagination.
     */
    @Transactional(readOnly = true)
    public Page<Progress> findByHobbyPaged(Hobby hobby, Pageable pageable) {
        return progressRepository.findByHobbyOrderByDateDesc(hobby, pageable);
    }

    /**
     * Find all progress entries for a user (paginated).
     */
    @Transactional(readOnly = true)
    public Page<Progress> findAllByUserId(Long userId, Pageable pageable) {
        return progressRepository.findAllByUserId(userId, pageable);
    }

    // ─── Analytics & Aggregations ──────────────────────────────────────────────

    /**
     * Calculate weekly hours for a user (current week Mon-Sun).
     */
    @Transactional(readOnly = true)
    public Double getWeeklyHoursForUser(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1); // Monday
        LocalDate endOfWeek = startOfWeek.plusDays(6);                                // Sunday
        Double hours = progressRepository.sumHoursByUserAndDateRange(userId, startOfWeek, endOfWeek);
        return hours != null ? hours : 0.0;
    }

    /**
     * Get daily hours data for chart (last N days).
     */
    @Transactional(readOnly = true)
    public List<Object[]> getDailyHoursForChart(Long userId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        return progressRepository.getDailyHoursByUserAndDateRange(userId, startDate, endDate);
    }

    /**
     * Get per-hobby total hours for bar chart.
     */
    @Transactional(readOnly = true)
    public List<Object[]> getHobbyHoursForChart(Long userId) {
        return progressRepository.getTotalHoursByHobbyForUser(userId);
    }

    /**
     * Get average daily rating trend for a user (last N days).
     */
    @Transactional(readOnly = true)
    public List<Object[]> getRatingTrendForChart(Long userId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        return progressRepository.getAvgRatingByDateForUser(userId, startDate, endDate);
    }

    /**
     * Count total progress entries for a user.
     */
    @Transactional(readOnly = true)
    public long countByUserId(Long userId) {
        return progressRepository.countByUserId(userId);
    }
}
