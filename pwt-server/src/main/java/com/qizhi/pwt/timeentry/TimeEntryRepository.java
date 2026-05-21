package com.qizhi.pwt.timeentry;

import com.qizhi.pwt.timeentry.model.TimeEntry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByUserIdAndEntryDateOrderByCreatedAtAsc(Long userId, LocalDate entryDate);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByUserIdAndEntryDateAndStatusOrderByCreatedAtAsc(Long userId, LocalDate entryDate, String status);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByProjectId(Long projectId);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByProjectIdInAndStatusOrderByUser_IdAscEntryDateAsc(List<Long> projectIds, String status);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByProjectIdInAndEntryDateBetweenOrderByProjectIdAscUser_IdAsc(
            List<Long> projectIds, LocalDate startDate, LocalDate endDate);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, String status);

    boolean existsByUserIdAndProjectIdAndEntryDate(Long userId, Long projectId, LocalDate entryDate);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByProjectIdInAndEntryDateBetween(List<Long> projectIds, LocalDate dateFrom, LocalDate dateTo);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByProjectIdInAndUserIdAndEntryDateBetween(List<Long> projectIds, Long userId, LocalDate dateFrom, LocalDate dateTo);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByProjectIdAndEntryDateBetween(Long projectId, LocalDate dateFrom, LocalDate dateTo);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByProjectIdAndUserIdAndEntryDateBetween(Long projectId, Long userId, LocalDate dateFrom, LocalDate dateTo);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByEntryDateBetween(LocalDate dateFrom, LocalDate dateTo);

    @EntityGraph(attributePaths = {"project", "user"})
    List<TimeEntry> findByUserIdAndEntryDateBetween(Long userId, LocalDate dateFrom, LocalDate dateTo);

    long countByEntryDate(LocalDate entryDate);
}
