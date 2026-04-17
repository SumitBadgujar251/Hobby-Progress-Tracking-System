package com.hobbytracker.controller;

import com.hobbytracker.model.Hobby;
import com.hobbytracker.model.User;
import com.hobbytracker.service.HobbyService;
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

/**
 * HobbyController — Full CRUD for Hobby management.
 * Supports search, category filter, and pagination.
 */
@Controller
@RequestMapping("/hobbies")
public class HobbyController {

    private static final int PAGE_SIZE = 8;

    private final HobbyService hobbyService;
    private final UserService userService;

    @Autowired
    public HobbyController(HobbyService hobbyService, UserService userService) {
        this.hobbyService = hobbyService;
        this.userService = userService;
    }

    // ─── LIST ─────────────────────────────────────────────────────────────────

    @GetMapping
    public String listHobbies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "") String category,
            Model model) {

        User user = userService.getDefaultUser();
        PageRequest pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("startDate").descending());
        Page<Hobby> hobbyPage = hobbyService.getHobbiesForUser(user, query, category, pageable);

        model.addAttribute("user", user);
        model.addAttribute("activePage", "hobbies");
        model.addAttribute("hobbyPage", hobbyPage);
        model.addAttribute("hobbies", hobbyPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", hobbyPage.getTotalPages());
        model.addAttribute("query", query);
        model.addAttribute("category", category);
        model.addAttribute("categories", hobbyService.getCategoriesForUser(user));
        return "hobbies/list";
    }

    // ─── ADD FORM ─────────────────────────────────────────────────────────────

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("user", userService.getDefaultUser());
        model.addAttribute("activePage", "hobbies");
        model.addAttribute("hobby", new Hobby());
        model.addAttribute("formTitle", "Add New Hobby");
        model.addAttribute("isEdit", false);
        return "hobbies/form";
    }

    @PostMapping("/add")
    public String addHobby(@Valid @ModelAttribute Hobby hobby,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.getDefaultUser());
            model.addAttribute("activePage", "hobbies");
            model.addAttribute("formTitle", "Add New Hobby");
            model.addAttribute("isEdit", false);
            return "hobbies/form";
        }

        hobby.setUser(userService.getDefaultUser());
        hobbyService.save(hobby);
        redirectAttributes.addFlashAttribute("successMessage", "Hobby '" + hobby.getName() + "' added successfully!");
        return "redirect:/hobbies";
    }

    // ─── EDIT FORM ────────────────────────────────────────────────────────────

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        var hobbyOpt = hobbyService.findById(id);
        if (hobbyOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Hobby not found.");
            return "redirect:/hobbies";
        }
        model.addAttribute("user", userService.getDefaultUser());
        model.addAttribute("activePage", "hobbies");
        model.addAttribute("hobby", hobbyOpt.get());
        model.addAttribute("formTitle", "Edit Hobby");
        model.addAttribute("isEdit", true);
        return "hobbies/form";
    }

    @PostMapping("/edit/{id}")
    public String updateHobby(@PathVariable Long id,
                              @Valid @ModelAttribute Hobby hobby,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.getDefaultUser());
            model.addAttribute("activePage", "hobbies");
            model.addAttribute("formTitle", "Edit Hobby");
            model.addAttribute("isEdit", true);
            return "hobbies/form";
        }

        var existing = hobbyService.findById(id);
        if (existing.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Hobby not found.");
            return "redirect:/hobbies";
        }

        Hobby h = existing.get();
        h.setName(hobby.getName());
        h.setCategory(hobby.getCategory());
        h.setDescription(hobby.getDescription());
        h.setStartDate(hobby.getStartDate());
        hobbyService.save(h);

        redirectAttributes.addFlashAttribute("successMessage", "Hobby updated successfully!");
        return "redirect:/hobbies";
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    @PostMapping("/delete/{id}")
    public String deleteHobby(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        hobbyService.findById(id).ifPresentOrElse(
                hobby -> {
                    hobbyService.deleteById(id);
                    redirectAttributes.addFlashAttribute("successMessage",
                            "Hobby '" + hobby.getName() + "' deleted successfully.");
                },
                () -> redirectAttributes.addFlashAttribute("errorMessage", "Hobby not found.")
        );
        return "redirect:/hobbies";
    }
}
