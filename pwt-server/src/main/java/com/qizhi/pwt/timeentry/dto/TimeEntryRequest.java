package com.qizhi.pwt.timeentry.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class TimeEntryRequest {

    @NotNull
    @Min(1)
    private Long projectId;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate entryDate;

    @NotNull
    @Min(value = 1, message = "Duration must be greater than 0")
    private Integer durationMinutes;

    @Size(max = 500)
    private String note;

    public TimeEntryRequest() {}

    public TimeEntryRequest(Long projectId, LocalDate entryDate, Integer durationMinutes, String note) {
        this.projectId = projectId;
        this.entryDate = entryDate;
        this.durationMinutes = durationMinutes;
        this.note = note;
    }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
