package com.hobbytracker.controller;

import com.hobbytracker.model.Goal;
import com.hobbytracker.model.Hobby;
import com.hobbytracker.service.GoalService;
import com.hobbytracker.service.HobbyService;
import com.hobbytracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * GoalController — Full CRUD for goals, plus status toggling.
 * Goals can be viewed globally or filtered per hobby.
 */
@Controller
@RequestMapping("/goals")
public class GoalController {

    private static final int PAGE_SIZE = 10;

    private final GoalService goalService;
    private final HobbyService hobbyService;
    private final UserService userService;

    @Autowired
    public GoalController(GoalService goalService,
                          HobbyService hobbyService,
                          UserService userService) {
        this.goalService = goalService;
        this.hobbyService = hobbyService;
        this.userService = userService;
    }

    // ─── LIST ─────────────────────────────────────────────────────────────────

    @GetMapping
    public String listGoals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Long hobbyId,
            Model model) {

        var user = userService.getDefaultUser();
        PageRequest pageable = PageRequest.of(page, PAGE_SIZE);

        Page<Goal> goalPage;
        Hobby selectedHobby = null;

        if (hobbyId != null) {
            var hobbyOpt = hobbyService.findById(hobbyId);
            if (hobbyOpt.isPresent()) {
                selectedHobby = hobbyOpt.get();
                goalPage = goalService.findAllByUserId(user.getId(), pageable); // reuse, filter in template
            } else {
                goalPage = goalService.findAllByUserId(user.getId(), pageable);
            }
        } else {
            goalPage = goalService.findAllByUserId(user.getId(), pageable);
        }

        List<Hobby> allHobbies = hobbyService.getAllHobbiesForUser(user);

        model.addAttribute("user", user);
        model.addAttribute("activePage", "goals");
        model.addAttribute("goalPage", goalPage);
        model.addAttribute("goals", goalPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", goalPage.getTotalPages());
        model.addAttribute("allHobbies", allHobbies);
        model.addAttribute("selectedHobbyId", hobbyId);
        model.addAttribute("selectedHobby", selectedHobby);
        model.addAttribute("totalGoals", goalService.countTotalGoals(user.getId()));
        model.addAttribute("activeGoals", goalService.countActiveGoals(user.getId()));
        model.addAttribute("completedGoals", goalService.countCompletedGoals(user.getId()));
        model.addAttribute("completionPct", goalService.getCompletionPercentage(user.getId()));

        return "goals/list";
    }

    // ─── ADD FORM ─────────────────────────────────────────────────────────────

    @GetMapping("/add")
    public String showAddForm(@RequestParam(required = false) Long hobbyId, Model model) {
        var user = userService.getDefaultUser();
        Goal goal = new Goal();

        if (hobbyId != null) {
            hobbyService.findById(hobbyId).ifPresent(goal::setHobby);
        }

        model.addAttribute("user", user);
        model.addAttribute("activePage", "goals");
        model.addAttribute("goal", goal);
        model.addAttribute("allHobbies", hobbyService.getAllHobbiesForUser(user));
        model.addAttribute("selectedHobbyId", hobbyId);
        return "goals/form";
    }

    @PostMapping("/add")
    public String addGoal(@Valid @ModelAttribute Goal goal,
                          BindingResult bindingResult,
                          @RequestParam Long hobbyId,
                          Model model,
                          RedirectAttributes redirectAttributes) {

        var user = userService.getDefaultUser();

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("activePage", "goals");
            model.addAttribute("allHobbies", hobbyService.getAllHobbiesForUser(user));
            model.addAttribute("selectedHobbyId", hobbyId);
            return "goals/form";
        }

        var hobbyOpt = hobbyService.findById(hobbyId);
        if (hobbyOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Selected hobby not found.");
            return "redirect:/goals";
        }

        goal.setHobby(hobbyOpt.get());
        goal.setStatus(Goal.STATUS_PENDING);
        goalService.save(goal);
        redirectAttributes.addFlashAttribute("successMessage", "Goal added successfully!");
        return "redirect:/goals";
    }

    // ─── TOGGLE STATUS ────────────────────────────────────────────────────────

    @PostMapping("/toggle/{id}")
    public String toggleGoalStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Goal updated = goalService.toggleStatus(id);
            String msg = updated.isCompleted() ? "Goal marked as completed! 🎉" : "Goal marked as pending.";
            redirectAttributes.addFlashAttribute("successMessage", msg);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Goal not found.");
        }
        return "redirect:/goals";
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    @PostMapping("/delete/{id}")
    public String deleteGoal(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        goalService.findById(id).ifPresentOrElse(
                g -> {
                    goalService.deleteById(id);
                    redirectAttributes.addFlashAttribute("successMessage", "Goal deleted.");
                },
                () -> redirectAttributes.addFlashAttribute("errorMessage", "Goal not found.")
        );
        return "redirect:/goals";
    }
}
