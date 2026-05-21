package com.qizhi.pwt.timeentry.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class TimeEntryUpdateRequest {

    @Min(value = 1, message = "Duration must be greater than 0")
    private Integer durationMinutes;

    @Size(max = 500)
    private String note;

    public TimeEntryUpdateRequest() {}

    public TimeEntryUpdateRequest(Integer durationMinutes, String note) {
        this.durationMinutes = durationMinutes;
        this.note = note;
    }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
