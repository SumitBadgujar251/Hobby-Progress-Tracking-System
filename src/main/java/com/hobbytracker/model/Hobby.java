package com.hobbytracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Hobby entity — represents a hobby belonging to the default user.
 * Contains progress logs and goals via one-to-many relationships.
 */
@Entity
@Table(name = "hobbies")
public class Hobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Hobby name is required")
    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "start_date")
    private LocalDate startDate;

    @OneToMany(mappedBy = "hobby", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Progress> progressLogs = new ArrayList<>();

    @OneToMany(mappedBy = "hobby", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Goal> goals = new ArrayList<>();

    // ─── Constructors ─────────────────────────────────────────────────────────

    public Hobby() {}

    public Hobby(User user, String name, String category, String description, LocalDate startDate) {
        this.user = user;
        this.name = name;
        this.category = category;
        this.description = description;
        this.startDate = startDate;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public List<Progress> getProgressLogs() { return progressLogs; }
    public void setProgressLogs(List<Progress> progressLogs) { this.progressLogs = progressLogs; }

    public List<Goal> getGoals() { return goals; }
    public void setGoals(List<Goal> goals) { this.goals = goals; }

    /**
     * Calculates total hours spent on this hobby across all progress logs.
     */
    public double getTotalHours() {
        return progressLogs.stream()
                .mapToDouble(Progress::getHours)
                .sum();
    }

    /**
     * Returns count of completed goals for this hobby.
     */
    public long getCompletedGoalsCount() {
        return goals.stream()
                .filter(g -> "COMPLETED".equalsIgnoreCase(g.getStatus()))
                .count();
    }

    @Override
    public String toString() {
        return "Hobby{id=" + id + ", name='" + name + "', category='" + category + "'}";
    }
}
