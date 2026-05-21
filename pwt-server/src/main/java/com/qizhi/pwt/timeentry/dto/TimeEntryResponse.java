package com.qizhi.pwt.timeentry.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TimeEntryResponse {

    private Long id;
    private Long userId;
    private String userName;
    private Long projectId;
    private String projectName;
    private LocalDate entryDate;
    private Integer durationMinutes;
    private String note;
    private String status;
    private Instant submissionTimestamp;
    private LocalDate originalEntryDate;
    private Instant createdAt;
    private String rejectionReason;
    private String rejectedByPmName;

    public TimeEntryResponse() {}

    public TimeEntryResponse(Long id, Long projectId, String projectName, LocalDate entryDate,
                             Integer durationMinutes, String note, String status,
                             Instant submissionTimestamp, LocalDate originalEntryDate,
                             Instant createdAt) {
        this(id, projectId, projectName, entryDate, durationMinutes, note, status,
             submissionTimestamp, originalEntryDate, createdAt, null, null);
    }

    public TimeEntryResponse(Long id, Long projectId, String projectName, LocalDate entryDate,
                             Integer durationMinutes, String note, String status,
                             Instant submissionTimestamp, LocalDate originalEntryDate,
                             Instant createdAt, String rejectionReason, String rejectedByPmName) {
        this.id = id;
        this.projectId = projectId;
        this.projectName = projectName;
        this.entryDate = entryDate;
        this.durationMinutes = durationMinutes;
        this.note = note;
        this.status = status;
        this.submissionTimestamp = submissionTimestamp;
        this.originalEntryDate = originalEntryDate;
        this.createdAt = createdAt;
        this.rejectionReason = rejectionReason;
        this.rejectedByPmName = rejectedByPmName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getSubmissionTimestamp() { return submissionTimestamp; }
    public void setSubmissionTimestamp(Instant submissionTimestamp) { this.submissionTimestamp = submissionTimestamp; }

    public LocalDate getOriginalEntryDate() { return originalEntryDate; }
    public void setOriginalEntryDate(LocalDate originalEntryDate) { this.originalEntryDate = originalEntryDate; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getRejectedByPmName() { return rejectedByPmName; }
    public void setRejectedByPmName(String rejectedByPmName) { this.rejectedByPmName = rejectedByPmName; }
}
