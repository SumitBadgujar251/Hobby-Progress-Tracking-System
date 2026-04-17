package com.hobbytracker.service;

import com.hobbytracker.model.Hobby;
import com.hobbytracker.model.User;
import com.hobbytracker.repository.HobbyRepository;
import com.hobbytracker.repository.ProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for Hobby business logic.
 * Provides CRUD operations, search, filtering, and total hours calculation.
 */
@Service
@Transactional
public class HobbyService {

    private final HobbyRepository hobbyRepository;
    private final ProgressRepository progressRepository;

    @Autowired
    public HobbyService(HobbyRepository hobbyRepository,
                        ProgressRepository progressRepository) {
        this.hobbyRepository = hobbyRepository;
        this.progressRepository = progressRepository;
    }

    // ─── CRUD Operations ──────────────────────────────────────────────────────

    /**
     * Save a new or updated hobby.
     */
    public Hobby save(Hobby hobby) {
        return hobbyRepository.save(hobby);
    }

    /**
     * Find a hobby by its ID.
     */
    public Optional<Hobby> findById(Long id) {
        return hobbyRepository.findById(id);
    }

    /**
     * Delete a hobby by ID.
     */
    public void deleteById(Long id) {
        hobbyRepository.deleteById(id);
    }

    // ─── Listing & Pagination ─────────────────────────────────────────────────

    /**
     * Get all hobbies for a user with pagination support.
     * If a search query is provided, filters by name/category/description.
     */
    @Transactional(readOnly = true)
    public Page<Hobby> getHobbiesForUser(User user, String query, String category, Pageable pageable) {
        if (query != null && !query.trim().isEmpty()) {
            return hobbyRepository.searchByUser(user, query.trim(), pageable);
        }
        if (category != null && !category.trim().isEmpty()) {
            return hobbyRepository.findByUserAndCategory(user, category, pageable);
        }
        return hobbyRepository.findByUser(user, pageable);
    }

    /**
     * Get all hobbies for a user (no pagination).
     */
    @Transactional(readOnly = true)
    public List<Hobby> getAllHobbiesForUser(User user) {
        return hobbyRepository.findByUser(user);
    }

    /**
     * Count total hobbies for a user.
     */
    @Transactional(readOnly = true)
    public long countHobbiesForUser(User user) {
        return hobbyRepository.countByUser(user);
    }

    /**
     * Get distinct categories for a user's hobbies (for filter dropdown).
     */
    @Transactional(readOnly = true)
    public List<String> getCategoriesForUser(User user) {
        return hobbyRepository.findDistinctCategoriesByUser(user);
    }

    // ─── Business Logic ───────────────────────────────────────────────────────

    /**
     * Compute total hours spent on a specific hobby.
     */
    @Transactional(readOnly = true)
    public Double getTotalHoursForHobby(Hobby hobby) {
        Double total = progressRepository.sumHoursByHobby(hobby);
        return total != null ? total : 0.0;
    }
}
