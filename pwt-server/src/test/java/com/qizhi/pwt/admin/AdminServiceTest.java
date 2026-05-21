package com.qizhi.pwt.admin;

import com.qizhi.pwt.admin.dto.AdminSummaryResponse;
import com.qizhi.pwt.approval.ApprovalRepository;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private TimeEntryRepository timeEntryRepository;
    @Mock
    private ApprovalRepository approvalRepository;

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(userRepository, projectRepository, timeEntryRepository, approvalRepository);
    }

    @Test
    void getSummary_shouldReturnAggregatedCounts() {
        when(userRepository.count()).thenReturn(100L);
        when(userRepository.countByActive(true)).thenReturn(85L);
        when(projectRepository.countByStatus("active")).thenReturn(12L);
        when(timeEntryRepository.countByEntryDate(LocalDate.now())).thenReturn(250L);
        when(approvalRepository.countByAction("PENDING")).thenReturn(7L);

        AdminSummaryResponse summary = adminService.getSummary();

        assertEquals(100L, summary.getTotalUsers());
        assertEquals(85L, summary.getActiveUsers());
        assertEquals(12L, summary.getActiveProjects());
        assertEquals(250L, summary.getEntriesToday());
        assertEquals(7L, summary.getPendingApprovalsCount());
    }

    @Test
    void getSummary_shouldReturnZeroForEmptySystem() {
        when(userRepository.count()).thenReturn(0L);
        when(userRepository.countByActive(true)).thenReturn(0L);
        when(projectRepository.countByStatus("active")).thenReturn(0L);
        when(timeEntryRepository.countByEntryDate(eq(LocalDate.now()))).thenReturn(0L);
        when(approvalRepository.countByAction("PENDING")).thenReturn(0L);

        AdminSummaryResponse summary = adminService.getSummary();

        assertEquals(0L, summary.getTotalUsers());
        assertEquals(0L, summary.getActiveUsers());
        assertEquals(0L, summary.getActiveProjects());
        assertEquals(0L, summary.getEntriesToday());
        assertEquals(0L, summary.getPendingApprovalsCount());
    }
}
