package com.hobbytracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Goal entity — represents a goal attached to a specific hobby.
 * Status can be PENDING or COMPLETED.
 */
@Entity
@Table(name = "goals")
public class Goal {

    /** Allowed statuses for a goal. */
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hobby_id", nullable = false)
    private Hobby hobby;

    @NotBlank(message = "Goal description is required")
    @Column(name = "goal_text", nullable = false, columnDefinition = "TEXT")
    private String goalText;

    @Column(nullable = false, length = 20)
    private String status = STATUS_PENDING;

    // ─── Constructors ─────────────────────────────────────────────────────────

    public Goal() {}

    public Goal(Hobby hobby, String goalText) {
        this.hobby = hobby;
        this.goalText = goalText;
        this.status = STATUS_PENDING;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Hobby getHobby() { return hobby; }
    public void setHobby(Hobby hobby) { this.hobby = hobby; }

    public String getGoalText() { return goalText; }
    public void setGoalText(String goalText) { this.goalText = goalText; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // ─── Business Logic ───────────────────────────────────────────────────────

    /**
     * Returns true if goal has been completed.
     */
    public boolean isCompleted() {
        return STATUS_COMPLETED.equalsIgnoreCase(this.status);
    }

    /**
     * Toggles the goal status between PENDING and COMPLETED.
     */
    public void toggleStatus() {
        this.status = isCompleted() ? STATUS_PENDING : STATUS_COMPLETED;
    }

    /**
     * Returns a Bootstrap badge class based on status.
     */
    public String getStatusBadgeClass() {
        return isCompleted() ? "badge bg-success" : "badge bg-warning text-dark";
    }

    @Override
    public String toString() {
        return "Goal{id=" + id + ", goalText='" + goalText + "', status='" + status + "'}";
    }
}
