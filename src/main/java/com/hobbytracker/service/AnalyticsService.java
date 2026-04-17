package com.hobbytracker.service;

import com.hobbytracker.repository.GoalRepository;
import com.hobbytracker.repository.HobbyRepository;
import com.hobbytracker.repository.ProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service providing aggregated analytics data for the Analytics page.
 * Transforms raw repository data into Chart.js-ready structures.
 */
@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private final ProgressRepository progressRepository;
    private final GoalRepository goalRepository;
    private final HobbyRepository hobbyRepository;

    @Autowired
    public AnalyticsService(ProgressRepository progressRepository,
                             GoalRepository goalRepository,
                             HobbyRepository hobbyRepository) {
        this.progressRepository = progressRepository;
        this.goalRepository = goalRepository;
        this.hobbyRepository = hobbyRepository;
    }

    /**
     * Returns daily hours data for the last `days` days.
     * Output format: { labels: [...], data: [...] }
     */
    public Map<String, Object> getDailyHoursChartData(Long userId, int days) {
        List<Object[]> raw = progressRepository.getDailyHoursByUserAndDateRange(
                userId,
                java.time.LocalDate.now().minusDays(days - 1),
                java.time.LocalDate.now()
        );

        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();

        for (Object[] row : raw) {
            labels.add(row[0].toString());
            data.add(row[1] instanceof Double ? (Double) row[1] : ((Number) row[1]).doubleValue());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("labels", labels);
        result.put("data", data);
        return result;
    }

    /**
     * Returns per-hobby total hours for bar chart.
     * Output format: { labels: [...], data: [...] }
     */
    public Map<String, Object> getHobbyHoursChartData(Long userId) {
        List<Object[]> raw = progressRepository.getTotalHoursByHobbyForUser(userId);

        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();

        for (Object[] row : raw) {
            labels.add((String) row[0]);
            data.add(row[1] instanceof Double ? (Double) row[1] : ((Number) row[1]).doubleValue());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("labels", labels);
        result.put("data", data);
        return result;
    }

    /**
     * Returns average daily rating trend data for the last `days` days.
     * Output format: { labels: [...], data: [...] }
     */
    public Map<String, Object> getRatingTrendChartData(Long userId, int days) {
        List<Object[]> raw = progressRepository.getAvgRatingByDateForUser(
                userId,
                java.time.LocalDate.now().minusDays(days - 1),
                java.time.LocalDate.now()
        );

        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();

        for (Object[] row : raw) {
            labels.add(row[0].toString());
            data.add(row[1] instanceof Double ? (Double) row[1] : ((Number) row[1]).doubleValue());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("labels", labels);
        result.put("data", data);
        return result;
    }

    /**
     * Returns the name of the most active hobby (most total hours).
     */
    public String getMostActiveHobby(Long userId) {
        List<Object[]> raw = progressRepository.getTotalHoursByHobbyForUser(userId);
        if (raw == null || raw.isEmpty()) return "None yet";
        return (String) raw.get(0)[0];
    }

    /**
     * Returns goal completion stats.
     * Output format: { total, completed, pending, percentage }
     */
    public Map<String, Object> getGoalStats(Long userId) {
        long total = goalRepository.countByUserId(userId);
        long completed = goalRepository.countCompletedGoalsByUserId(userId);
        long pending = goalRepository.countActiveGoalsByUserId(userId);
        int percentage = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", total);
        stats.put("completed", completed);
        stats.put("pending", pending);
        stats.put("percentage", percentage);
        return stats;
    }
}
