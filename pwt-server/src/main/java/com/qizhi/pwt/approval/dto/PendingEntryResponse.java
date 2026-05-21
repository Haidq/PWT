package com.qizhi.pwt.approval.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PendingEntryResponse {

    private Long id;
    private Long projectId;
    private String projectName;
    private LocalDate entryDate;
    private Integer durationMinutes;
    private String note;
    private String status;
    private Instant submissionTimestamp;
    private LocalDate originalEntryDate;

    public PendingEntryResponse() {}

    public PendingEntryResponse(Long id, Long projectId, String projectName, LocalDate entryDate,
                                 Integer durationMinutes, String note, String status,
                                 Instant submissionTimestamp, LocalDate originalEntryDate) {
        this.id = id;
        this.projectId = projectId;
        this.projectName = projectName;
        this.entryDate = entryDate;
        this.durationMinutes = durationMinutes;
        this.note = note;
        this.status = status;
        this.submissionTimestamp = submissionTimestamp;
        this.originalEntryDate = originalEntryDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
}
