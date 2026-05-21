package com.qizhi.pwt.timeentry.model;

import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.user.model.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "time_entries")
public class TimeEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "submission_timestamp", nullable = false)
    private Instant submissionTimestamp;

    @Column(name = "original_entry_date", nullable = false)
    private LocalDate originalEntryDate;

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (submissionTimestamp == null) {
            submissionTimestamp = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public TimeEntry() {}

    public TimeEntry(User user, Project project, LocalDate entryDate, Integer durationMinutes,
                     String note, String status, LocalDate originalEntryDate) {
        this.user = user;
        this.project = project;
        this.entryDate = entryDate;
        this.durationMinutes = durationMinutes;
        this.note = note;
        this.status = status;
        this.originalEntryDate = originalEntryDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public Instant getSubmissionTimestamp() { return submissionTimestamp; }
    public void setSubmissionTimestamp(Instant submissionTimestamp) { this.submissionTimestamp = submissionTimestamp; }

    public LocalDate getOriginalEntryDate() { return originalEntryDate; }
    public void setOriginalEntryDate(LocalDate originalEntryDate) { this.originalEntryDate = originalEntryDate; }

    public Instant getCreatedAt() { return createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
}
