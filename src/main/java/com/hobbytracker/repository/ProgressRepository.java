package com.hobbytracker.repository;

import com.hobbytracker.model.Hobby;
import com.hobbytracker.model.Progress;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Progress entity.
 * Contains custom JPQL queries for aggregations and analytics.
 */
@Repository
public interface ProgressRepository extends JpaRepository<Progress, Long> {

    /** Find all progress entries for a hobby, ordered by date desc. */
    List<Progress> findByHobbyOrderByDateDesc(Hobby hobby);

    /** Find all progress entries for a hobby with pagination. */
    Page<Progress> findByHobbyOrderByDateDesc(Hobby hobby, Pageable pageable);

    /** Sum total hours for a specific hobby. */
    @Query("SELECT COALESCE(SUM(p.hours), 0) FROM Progress p WHERE p.hobby = :hobby")
    Double sumHoursByHobby(@Param("hobby") Hobby hobby);

    /** Sum hours for all hobbies of a user in the current week. */
    @Query("SELECT COALESCE(SUM(p.hours), 0) FROM Progress p " +
           "WHERE p.hobby.user.id = :userId AND p.date BETWEEN :startDate AND :endDate")
    Double sumHoursByUserAndDateRange(@Param("userId") Long userId,
                                      @Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);

    /** Get daily hours totals for a user in a date range — for charts. */
    @Query("SELECT p.date, SUM(p.hours) FROM Progress p " +
           "WHERE p.hobby.user.id = :userId AND p.date BETWEEN :startDate AND :endDate " +
           "GROUP BY p.date ORDER BY p.date")
    List<Object[]> getDailyHoursByUserAndDateRange(@Param("userId") Long userId,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    /** Get per-hobby total hours for a user — for charts. */
    @Query("SELECT p.hobby.name, SUM(p.hours) FROM Progress p " +
           "WHERE p.hobby.user.id = :userId " +
           "GROUP BY p.hobby.name ORDER BY SUM(p.hours) DESC")
    List<Object[]> getTotalHoursByHobbyForUser(@Param("userId") Long userId);

    /** Get average rating over time for a hobby — for rating trend chart. */
    @Query("SELECT p.date, AVG(p.rating) FROM Progress p " +
           "WHERE p.hobby.user.id = :userId AND p.date BETWEEN :startDate AND :endDate " +
           "GROUP BY p.date ORDER BY p.date")
    List<Object[]> getAvgRatingByDateForUser(@Param("userId") Long userId,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    /** Find all progress for all hobbies belonging to a user. */
    @Query("SELECT p FROM Progress p WHERE p.hobby.user.id = :userId ORDER BY p.date DESC")
    Page<Progress> findAllByUserId(@Param("userId") Long userId, Pageable pageable);

    /** Count total progress entries for a user. */
    @Query("SELECT COUNT(p) FROM Progress p WHERE p.hobby.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
}
