package com.qizhi.pwt.report;

import com.qizhi.pwt.approval.ApprovalService;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.timeentry.model.TimeEntry;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock private TimeEntryRepository timeEntryRepository;
    @Mock private ApprovalService approvalService;

    private ReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(timeEntryRepository, approvalService);
    }

    private User pmoUser() {
        User u = new User("pmo", "pmo@test.com", "hash", "PMO User", Role.PMO);
        u.setId(1L);
        return u;
    }

    private User pmUser() {
        User u = new User("pm", "pm@test.com", "hash", "PM User", Role.PM);
        u.setId(2L);
        return u;
    }

    private Project sampleProject() {
        Project p = new Project("Project Alpha", "PA", "Alpha project");
        p.setId(1L);
        p.setStatus("active");
        return p;
    }

    private TimeEntry sampleEntry(Long id, User user, Project project, LocalDate date, Integer minutes, String status) {
        TimeEntry e = new TimeEntry(user, project, date, minutes, "test note", status, date);
        e.setId(id);
        e.setSubmissionTimestamp(Instant.now());
        return e;
    }

    @Test
    void generateCsv_shouldIncludeBOMAndHeaders() throws Exception {
        User pmo = pmoUser();
        Project project = sampleProject();
        TimeEntry entry = sampleEntry(1L, pmo, project, LocalDate.of(2026, 1, 15), 480, "APPROVED");

        when(timeEntryRepository.findByEntryDateBetween(any(), any()))
                .thenReturn(List.of(entry));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        reportService.exportCsv(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                null, null, pmo, baos);

        String content = baos.toString("UTF-8");
        assertTrue(content.length() > 0, "Should have content");
        // Skip BOM (first char) to check headers
        String withoutBom = content.substring(1);
        assertTrue(withoutBom.startsWith("\"date\",\"user_name\",\"project_name\""), "Should have CSV headers: " + withoutBom.substring(0, Math.min(80, withoutBom.length())));
        assertTrue(withoutBom.contains("Project Alpha"), "Should contain project name");
        assertTrue(withoutBom.contains("PMO User"), "Should contain user name");
    }

    @Test
    void generateCsv_emptyResults_shouldProduceHeadersOnly() throws Exception {
        User pmo = pmoUser();
        when(timeEntryRepository.findByEntryDateBetween(any(), any()))
                .thenReturn(List.of());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        reportService.exportCsv(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                null, null, pmo, baos);

        String content = baos.toString("UTF-8");
        assertTrue(content.length() > 0, "Should have content");
        String withoutBom = content.substring(1);
        assertTrue(withoutBom.startsWith("\"date\",\"user_name\",\"project_name\""), "Should have headers: " + withoutBom.substring(0, Math.min(60, withoutBom.length())));
        // Only header row (no data rows = 1 header line)
        long lines = withoutBom.chars().filter(c -> c == '\n').count();
        assertEquals(1, lines, "Should only have header line. Content: " + withoutBom);
    }

    @Test
    void generateXlsx_shouldCreateWorkbookWithData() throws Exception {
        User pmo = pmoUser();
        Project project = sampleProject();
        TimeEntry entry = sampleEntry(1L, pmo, project, LocalDate.of(2026, 1, 15), 480, "APPROVED");

        when(timeEntryRepository.findByEntryDateBetween(any(), any()))
                .thenReturn(List.of(entry));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        reportService.exportXlsx(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                null, null, pmo, baos);

        byte[] xlsxBytes = baos.toByteArray();
        assertTrue(xlsxBytes.length > 0, "XLSX file should have content");
        assertEquals(0x50, xlsxBytes[0] & 0xFF, "XLSX should start with PK (ZIP) signature");
    }

    @Test
    void exportXlsx_emptyResults_shouldCreateWorkbookWithHeadersOnly() throws Exception {
        User pmo = pmoUser();
        when(timeEntryRepository.findByEntryDateBetween(any(), any()))
                .thenReturn(List.of());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        reportService.exportXlsx(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                null, null, pmo, baos);

        byte[] xlsxBytes = baos.toByteArray();
        assertTrue(xlsxBytes.length > 0, "XLSX file should have content even when empty");
        assertEquals(0x50, xlsxBytes[0] & 0xFF, "XLSX ZIP signature");
    }

    @Test
    void fetchExportData_pmUser_shouldScopeToManagedProjects() {
        User pm = pmUser();
        when(approvalService.getManagedProjectIds(2L)).thenReturn(List.of(1L, 2L));
        when(timeEntryRepository.findByProjectIdInAndEntryDateBetween(anyList(), any(), any()))
                .thenReturn(List.of());

        List<TimeEntry> result = reportService.fetchExportData(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                null, null, pm);

        assertNotNull(result);
        verify(timeEntryRepository).findByProjectIdInAndEntryDateBetween(
                List.of(1L, 2L), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
    }

    @Test
    void fetchExportData_pmoUser_shouldSeeAllEntries() {
        User pmo = pmoUser();
        when(timeEntryRepository.findByEntryDateBetween(any(), any()))
                .thenReturn(List.of());

        List<TimeEntry> result = reportService.fetchExportData(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                null, null, pmo);

        assertNotNull(result);
        verify(timeEntryRepository).findByEntryDateBetween(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
    }

    @Test
    void fetchExportData_pmWithProjectFilter_shouldFilterWithinManagedScope() {
        User pm = pmUser();
        when(approvalService.getManagedProjectIds(2L)).thenReturn(List.of(1L, 2L));
        when(timeEntryRepository.findByProjectIdAndEntryDateBetween(any(), any(), any()))
                .thenReturn(List.of());

        reportService.fetchExportData(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                1L, null, pm);

        verify(timeEntryRepository).findByProjectIdAndEntryDateBetween(
                1L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
    }

    @Test
    void fetchExportData_pmWithProjectOutsideScope_shouldReturnEmpty() {
        User pm = pmUser();
        when(approvalService.getManagedProjectIds(2L)).thenReturn(List.of(1L, 2L));

        List<TimeEntry> result = reportService.fetchExportData(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                99L, null, pm);

        assertTrue(result.isEmpty());
        verifyNoInteractions(timeEntryRepository);
    }
}
