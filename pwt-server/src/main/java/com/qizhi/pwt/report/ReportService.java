package com.qizhi.pwt.report;

import com.opencsv.CSVWriter;
import com.qizhi.pwt.approval.ApprovalService;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.timeentry.model.TimeEntry;
import com.qizhi.pwt.user.model.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class ReportService {

    private final TimeEntryRepository timeEntryRepository;
    private final ApprovalService approvalService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final String[] CSV_HEADERS = {
            "date", "user_name", "project_name", "project_code",
            "duration_hours", "note", "status", "submission_timestamp"
    };

    public ReportService(TimeEntryRepository timeEntryRepository,
                         ApprovalService approvalService) {
        this.timeEntryRepository = timeEntryRepository;
        this.approvalService = approvalService;
    }

    public void exportCsv(LocalDate dateFrom, LocalDate dateTo,
                          Long projectId, Long userId, User principal,
                          OutputStream outputStream) throws Exception {
        List<TimeEntry> entries = fetchExportData(dateFrom, dateTo, projectId, userId, principal);

        outputStream.write(0xEF);
        outputStream.write(0xBB);
        outputStream.write(0xBF);

        try (CSVWriter writer = new CSVWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
            writer.writeNext(CSV_HEADERS);
            for (TimeEntry e : entries) {
                writer.writeNext(toCsvRow(e));
            }
            writer.flush();
        }
    }

    public void exportXlsx(LocalDate dateFrom, LocalDate dateTo,
                           Long projectId, Long userId, User principal,
                           OutputStream outputStream) throws Exception {
        List<TimeEntry> entries = fetchExportData(dateFrom, dateTo, projectId, userId, principal);

        SXSSFWorkbook workbook = new SXSSFWorkbook(100);
        try {
            Sheet sheet = workbook.createSheet("Export");

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < CSV_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(CSV_HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (TimeEntry e : entries) {
                Row row = sheet.createRow(rowNum++);
                Object[] values = toXlsxRow(e);
                for (int i = 0; i < values.length; i++) {
                    Cell cell = row.createCell(i);
                    Object val = values[i];
                    if (val instanceof Number) {
                        cell.setCellValue(((Number) val).doubleValue());
                    } else {
                        cell.setCellValue(val != null ? val.toString() : "");
                    }
                }
            }

            ((org.apache.poi.xssf.streaming.SXSSFSheet) sheet).trackAllColumnsForAutoSizing();
            for (int i = 0; i < CSV_HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            outputStream.flush();
        } finally {
            workbook.dispose();
        }
    }

    List<TimeEntry> fetchExportData(LocalDate dateFrom, LocalDate dateTo,
                                    Long projectId, Long userId, User principal) {
        boolean isPmOnly = principal.getRole() == Role.PM;

        if (isPmOnly) {
            List<Long> managedIds = approvalService.getManagedProjectIds(principal.getId());
            if (managedIds.isEmpty()) {
                return List.of();
            }
            if (projectId != null && !managedIds.contains(projectId)) {
                return List.of();
            }
            Long effectiveProjectId = projectId;
            if (effectiveProjectId != null && userId != null) {
                return timeEntryRepository.findByProjectIdAndUserIdAndEntryDateBetween(
                        effectiveProjectId, userId, dateFrom, dateTo);
            } else if (effectiveProjectId != null) {
                return timeEntryRepository.findByProjectIdAndEntryDateBetween(
                        effectiveProjectId, dateFrom, dateTo);
            } else if (userId != null) {
                return timeEntryRepository.findByProjectIdInAndUserIdAndEntryDateBetween(
                        managedIds, userId, dateFrom, dateTo);
            } else {
                return timeEntryRepository.findByProjectIdInAndEntryDateBetween(
                        managedIds, dateFrom, dateTo);
            }
        } else {
            // PMO or ADMIN — full access
            if (projectId != null && userId != null) {
                return timeEntryRepository.findByProjectIdAndUserIdAndEntryDateBetween(
                        projectId, userId, dateFrom, dateTo);
            } else if (projectId != null) {
                return timeEntryRepository.findByProjectIdAndEntryDateBetween(
                        projectId, dateFrom, dateTo);
            } else if (userId != null) {
                return timeEntryRepository.findByUserIdAndEntryDateBetween(
                        userId, dateFrom, dateTo);
            } else {
                return timeEntryRepository.findByEntryDateBetween(dateFrom, dateTo);
            }
        }
    }

    private String[] toCsvRow(TimeEntry e) {
        return new String[]{
                e.getEntryDate() != null ? e.getEntryDate().format(DATE_FMT) : "",
                e.getUser() != null ? e.getUser().getDisplayName() : "",
                e.getProject() != null ? e.getProject().getName() : "",
                e.getProject() != null ? e.getProject().getCode() : "",
                e.getDurationMinutes() != null ? String.format(Locale.US, "%.2f", e.getDurationMinutes() / 60.0) : "0",
                e.getNote() != null ? e.getNote() : "",
                e.getStatus() != null ? e.getStatus() : "",
                e.getSubmissionTimestamp() != null
                        ? ZonedDateTime.ofInstant(e.getSubmissionTimestamp(), ZoneId.of("UTC")).toString()
                        : ""
        };
    }

    private Object[] toXlsxRow(TimeEntry e) {
        return new Object[]{
                e.getEntryDate() != null ? e.getEntryDate().toString() : "",
                e.getUser() != null ? e.getUser().getDisplayName() : "",
                e.getProject() != null ? e.getProject().getName() : "",
                e.getProject() != null ? e.getProject().getCode() : "",
                e.getDurationMinutes() != null ? e.getDurationMinutes() / 60.0 : 0,
                e.getNote() != null ? e.getNote() : "",
                e.getStatus() != null ? e.getStatus() : "",
                e.getSubmissionTimestamp() != null
                        ? ZonedDateTime.ofInstant(e.getSubmissionTimestamp(), ZoneId.of("UTC")).toString()
                        : ""
        };
    }
}
