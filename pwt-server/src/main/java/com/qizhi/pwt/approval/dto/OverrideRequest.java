package com.qizhi.pwt.approval.dto;

import jakarta.validation.constraints.NotNull;

public class OverrideRequest {

    @NotNull(message = "Corrected duration is required")
    private Integer correctedDurationMinutes;

    private String correctedNote;

    @NotNull(message = "Audit note is required")
    private String auditNote;

    public OverrideRequest() {}

    public OverrideRequest(Integer correctedDurationMinutes, String correctedNote, String auditNote) {
        this.correctedDurationMinutes = correctedDurationMinutes;
        this.correctedNote = correctedNote;
        this.auditNote = auditNote;
    }

    public Integer getCorrectedDurationMinutes() { return correctedDurationMinutes; }
    public void setCorrectedDurationMinutes(Integer correctedDurationMinutes) { this.correctedDurationMinutes = correctedDurationMinutes; }

    public String getCorrectedNote() { return correctedNote; }
    public void setCorrectedNote(String correctedNote) { this.correctedNote = correctedNote; }

    public String getAuditNote() { return auditNote; }
    public void setAuditNote(String auditNote) { this.auditNote = auditNote; }
}
