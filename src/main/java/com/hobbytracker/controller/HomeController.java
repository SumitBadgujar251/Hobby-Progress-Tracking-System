package com.hobbytracker.controller;

import com.hobbytracker.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * HomeController — handles the landing page and dashboard.
 */
@Controller
public class HomeController {

    private final UserService userService;
    private final HobbyService hobbyService;
    private final ProgressService progressService;
    private final GoalService goalService;

    @Autowired
    public HomeController(UserService userService,
                          HobbyService hobbyService,
                          ProgressService progressService,
                          GoalService goalService) {
        this.userService = userService;
        this.hobbyService = hobbyService;
        this.progressService = progressService;
        this.goalService = goalService;
    }

    /** Landing / Home page */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("user", userService.getDefaultUser());
        model.addAttribute("activePage", "home");
        return "home";
    }

    /** Dashboard with summary card stats */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        var user = userService.getDefaultUser();

        model.addAttribute("user", user);
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalHobbies", hobbyService.countHobbiesForUser(user));
        model.addAttribute("activeGoals", goalService.countActiveGoals(user.getId()));
        model.addAttribute("completedGoals", goalService.countCompletedGoals(user.getId()));
        model.addAttribute("weeklyHours", progressService.getWeeklyHoursForUser(user.getId()));
        model.addAttribute("totalProgress", progressService.countByUserId(user.getId()));
        model.addAttribute("completionPct", goalService.getCompletionPercentage(user.getId()));
        model.addAttribute("recentHobbies", hobbyService.getAllHobbiesForUser(user)
                .stream().limit(5).toList());

        return "dashboard";
    }
}
