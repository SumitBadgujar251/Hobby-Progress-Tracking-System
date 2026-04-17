package com.hobbytracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * Progress entity — represents a single practice session for a hobby.
 * Tracks date, hours spent, a rating (1-10), and optional notes.
 */
@Entity
@Table(name = "progress")
public class Progress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hobby_id", nullable = false)
    private Hobby hobby;

    @NotNull(message = "Date is required")
    @Column(nullable = false)
    private LocalDate date;

    @NotNull(message = "Hours is required")
    @DecimalMin(value = "0.1", message = "Hours must be at least 0.1")
    @DecimalMax(value = "24.0", message = "Hours cannot exceed 24")
    @Column(nullable = false)
    private Double hours;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 10, message = "Rating cannot exceed 10")
    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String notes;

    // ─── Constructors ─────────────────────────────────────────────────────────

    public Progress() {}

    public Progress(Hobby hobby, LocalDate date, Double hours, Integer rating, String notes) {
        this.hobby = hobby;
        this.date = date;
        this.hours = hours;
        this.rating = rating;
        this.notes = notes;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Hobby getHobby() { return hobby; }
    public void setHobby(Hobby hobby) { this.hobby = hobby; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Double getHours() { return hours; }
    public void setHours(Double hours) { this.hours = hours; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    /**
     * Returns a CSS color class based on the rating value.
     */
    public String getRatingColorClass() {
        if (rating >= 8) return "text-success";
        if (rating >= 5) return "text-warning";
        return "text-danger";
    }

    @Override
    public String toString() {
        return "Progress{id=" + id + ", date=" + date + ", hours=" + hours + ", rating=" + rating + "}";
    }
}
