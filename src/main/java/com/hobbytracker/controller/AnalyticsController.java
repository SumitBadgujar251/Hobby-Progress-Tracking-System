package com.hobbytracker.controller;

import com.hobbytracker.service.AnalyticsService;
import com.hobbytracker.service.ProgressService;
import com.hobbytracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * AnalyticsController — serves the analytics page and JSON endpoints for Chart.js.
 */
@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;

    @Autowired
    public AnalyticsController(AnalyticsService analyticsService, UserService userService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    /** Analytics overview page */
    @GetMapping
    public String analyticsPage(Model model) {
        var user = userService.getDefaultUser();
        Long userId = user.getId();

        model.addAttribute("user", user);
        model.addAttribute("activePage", "analytics");
        model.addAttribute("mostActiveHobby", analyticsService.getMostActiveHobby(userId));
        model.addAttribute("goalStats", analyticsService.getGoalStats(userId));

        return "analytics";
    }

    // ─── JSON API Endpoints for Chart.js ──────────────────────────────────────

    /** Daily hours line chart data (last N days, default 30) */
    @GetMapping("/api/daily-hours")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDailyHoursData(
            @RequestParam(defaultValue = "30") int days) {
        Long userId = userService.getDefaultUser().getId();
        return ResponseEntity.ok(analyticsService.getDailyHoursChartData(userId, days));
    }

    /** Per-hobby total hours bar chart */
    @GetMapping("/api/hobby-hours")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getHobbyHoursData() {
        Long userId = userService.getDefaultUser().getId();
        return ResponseEntity.ok(analyticsService.getHobbyHoursChartData(userId));
    }

    /** Rating trend line chart data */
    @GetMapping("/api/rating-trend")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRatingTrendData(
            @RequestParam(defaultValue = "30") int days) {
        Long userId = userService.getDefaultUser().getId();
        return ResponseEntity.ok(analyticsService.getRatingTrendChartData(userId, days));
    }

    /** Goal completion doughnut chart */
    @GetMapping("/api/goal-stats")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getGoalStats() {
        Long userId = userService.getDefaultUser().getId();
        return ResponseEntity.ok(analyticsService.getGoalStats(userId));
    }
}
