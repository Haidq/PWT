package com.qizhi.pwt.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class ExportRequest {

    @NotBlank
    private String format; // "csv" or "xlsx"

    @NotNull
    private LocalDate dateFrom;

    @NotNull
    private LocalDate dateTo;

    private Long projectId;

    private Long userId;

    public ExportRequest() {}

    public ExportRequest(String format, LocalDate dateFrom, LocalDate dateTo, Long projectId, Long userId) {
        this.format = format;
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
        this.projectId = projectId;
        this.userId = userId;
    }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public LocalDate getDateFrom() { return dateFrom; }
    public void setDateFrom(LocalDate dateFrom) { this.dateFrom = dateFrom; }

    public LocalDate getDateTo() { return dateTo; }
    public void setDateTo(LocalDate dateTo) { this.dateTo = dateTo; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
