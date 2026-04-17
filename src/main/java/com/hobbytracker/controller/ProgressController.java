package com.hobbytracker.controller;

import com.hobbytracker.model.Hobby;
import com.hobbytracker.model.Progress;
import com.hobbytracker.service.HobbyService;
import com.hobbytracker.service.ProgressService;
import com.hobbytracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * ProgressController — handles logging and viewing progress entries.
 * Progress entries can be filtered per hobby or shown globally.
 */
@Controller
@RequestMapping("/progress")
public class ProgressController {

    private static final int PAGE_SIZE = 10;

    private final ProgressService progressService;
    private final HobbyService hobbyService;
    private final UserService userService;

    @Autowired
    public ProgressController(ProgressService progressService,
                              HobbyService hobbyService,
                              UserService userService) {
        this.progressService = progressService;
        this.hobbyService = hobbyService;
        this.userService = userService;
    }

    // ─── LIST ALL ─────────────────────────────────────────────────────────────

    @GetMapping
    public String listProgress(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Long hobbyId,
            Model model) {

        var user = userService.getDefaultUser();
        PageRequest pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("date").descending());

        Page<Progress> progressPage;
        Hobby selectedHobby = null;

        if (hobbyId != null) {
            var hobbyOpt = hobbyService.findById(hobbyId);
            if (hobbyOpt.isPresent()) {
                selectedHobby = hobbyOpt.get();
                progressPage = progressService.findByHobbyPaged(selectedHobby, pageable);
            } else {
                progressPage = progressService.findAllByUserId(user.getId(), pageable);
            }
        } else {
            progressPage = progressService.findAllByUserId(user.getId(), pageable);
        }

        List<Hobby> allHobbies = hobbyService.getAllHobbiesForUser(user);

        model.addAttribute("user", user);
        model.addAttribute("activePage", "progress");
        model.addAttribute("progressPage", progressPage);
        model.addAttribute("progressList", progressPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", progressPage.getTotalPages());
        model.addAttribute("allHobbies", allHobbies);
        model.addAttribute("selectedHobbyId", hobbyId);
        model.addAttribute("selectedHobby", selectedHobby);

        return "progress/list";
    }

    // ─── ADD FORM ─────────────────────────────────────────────────────────────

    @GetMapping("/add")
    public String showAddForm(@RequestParam(required = false) Long hobbyId, Model model) {
        var user = userService.getDefaultUser();
        List<Hobby> allHobbies = hobbyService.getAllHobbiesForUser(user);

        Progress progress = new Progress();
        progress.setDate(java.time.LocalDate.now());
        progress.setRating(7);

        // Pre-select hobby if provided
        if (hobbyId != null) {
            hobbyService.findById(hobbyId).ifPresent(progress::setHobby);
        }

        model.addAttribute("user", user);
        model.addAttribute("activePage", "progress");
        model.addAttribute("progress", progress);
        model.addAttribute("allHobbies", allHobbies);
        model.addAttribute("selectedHobbyId", hobbyId);
        return "progress/form";
    }

    @PostMapping("/add")
    public String addProgress(@Valid @ModelAttribute Progress progress,
                              BindingResult bindingResult,
                              @RequestParam Long hobbyId,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        var user = userService.getDefaultUser();
        List<Hobby> allHobbies = hobbyService.getAllHobbiesForUser(user);

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("activePage", "progress");
            model.addAttribute("allHobbies", allHobbies);
            model.addAttribute("selectedHobbyId", hobbyId);
            return "progress/form";
        }

        var hobbyOpt = hobbyService.findById(hobbyId);
        if (hobbyOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Selected hobby not found.");
            return "redirect:/progress";
        }

        progress.setHobby(hobbyOpt.get());
        progressService.save(progress);
        redirectAttributes.addFlashAttribute("successMessage", "Progress entry logged successfully!");
        return "redirect:/progress";
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    @PostMapping("/delete/{id}")
    public String deleteProgress(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        progressService.findById(id).ifPresentOrElse(
                p -> {
                    progressService.deleteById(id);
                    redirectAttributes.addFlashAttribute("successMessage", "Progress entry deleted.");
                },
                () -> redirectAttributes.addFlashAttribute("errorMessage", "Progress entry not found.")
        );
        return "redirect:/progress";
    }
}
