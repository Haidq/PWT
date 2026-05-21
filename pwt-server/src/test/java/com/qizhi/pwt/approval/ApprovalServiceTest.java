package com.qizhi.pwt.approval;

import com.qizhi.pwt.approval.dto.OverrideRequest;
import com.qizhi.pwt.approval.dto.PendingEntryGroup;
import com.qizhi.pwt.approval.dto.ProjectSummaryResponse;
import com.qizhi.pwt.approval.dto.TeamMemberBreakdown;
import com.qizhi.pwt.approval.model.Approval;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.projectmember.ProjectMemberRepository;
import com.qizhi.pwt.projectmember.model.ProjectMember;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.timeentry.model.TimeEntry;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

    @Mock private TimeEntryRepository timeEntryRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private ProjectMemberRepository projectMemberRepository;
    @Mock private UserRepository userRepository;
    @Mock private ApprovalRepository approvalRepository;

    private ApprovalService approvalService;

    @BeforeEach
    void setUp() {
        approvalService = new ApprovalService(
                timeEntryRepository, projectRepository, projectMemberRepository, userRepository, approvalRepository);
    }

    private User pmUser() {
        User u = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        u.setId(2L);
        return u;
    }

    private User teamMember() {
        User u = new User("member", "m@test.com", "hash", "Team Member", Role.TEAM_MEMBER);
        u.setId(1L);
        return u;
    }

    private Project sampleProject() {
        User pm = pmUser();
        Project p = new Project("Test Project", "T-001", "A test project");
        p.setPmUser(pm);
        p.setId(1L);
        p.setStatus("active");
        return p;
    }

    private TimeEntry sampleEntry(Long id, Long userId, Long projectId, String status, int minutes, LocalDate date) {
        User user = new User("member", "m@test.com", "hash", "TM", Role.TEAM_MEMBER);
        user.setId(userId);
        user.setDisplayName("Team Member");
        Project project = new Project("P", "C", "desc");
        project.setId(projectId);
        project.setName("Project " + projectId);
        project.setStatus("active");
        TimeEntry e = new TimeEntry();
        e.setId(id);
        e.setUser(user);
        e.setProject(project);
        e.setStatus(status);
        e.setDurationMinutes(minutes);
        e.setEntryDate(date);
        return e;
    }

    // --- getSummary ---

    @Test
    void getSummary_daily_shouldReturnTodayEntries() {
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of(sampleProject()));
        when(projectMemberRepository.findByUserId(2L)).thenReturn(List.of());

        LocalDate today = LocalDate.now();
        TimeEntry e1 = sampleEntry(1L, 1L, 1L, "PENDING", 480, today);
        TimeEntry e2 = sampleEntry(2L, 1L, 1L, "APPROVED", 240, today);
        when(timeEntryRepository.findByProjectIdInAndEntryDateBetweenOrderByProjectIdAscUser_IdAsc(
                List.of(1L), today, today)).thenReturn(List.of(e1, e2));

        List<ProjectSummaryResponse> result = approvalService.getSummary(2L, "daily");

        assertEquals(1, result.size());
        ProjectSummaryResponse summary = result.get(0);
        assertEquals(1L, summary.getProjectId());
        assertEquals(720, summary.getTotalMinutes());
        assertEquals(1, summary.getPendingCount());
        assertEquals(1, summary.getApprovedCount());
        assertEquals(0, summary.getRejectedCount());
        assertNull(summary.getPreviousWeekTotalMinutes());
    }

    @Test
    void getSummary_weekly_shouldReturnWeekAndPreviousWeek() {
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of(sampleProject()));
        when(projectMemberRepository.findByUserId(2L)).thenReturn(List.of());

        LocalDate today = LocalDate.now();
        LocalDate mon = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sun = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        LocalDate prevMon = mon.minusDays(7);

        TimeEntry e1 = sampleEntry(1L, 1L, 1L, "PENDING", 480, mon);
        TimeEntry prev = sampleEntry(2L, 1L, 1L, "APPROVED", 360, prevMon);

        when(timeEntryRepository.findByProjectIdInAndEntryDateBetweenOrderByProjectIdAscUser_IdAsc(
                List.of(1L), mon, sun)).thenReturn(List.of(e1));
        when(timeEntryRepository.findByProjectIdInAndEntryDateBetweenOrderByProjectIdAscUser_IdAsc(
                List.of(1L), prevMon, mon.minusDays(1))).thenReturn(List.of(prev));

        List<ProjectSummaryResponse> result = approvalService.getSummary(2L, "weekly");

        assertEquals(1, result.size());
        assertEquals(360, result.get(0).getPreviousWeekTotalMinutes());
    }

    @Test
    void getSummary_noManagedProjects_shouldReturnEmpty() {
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of());
        when(projectMemberRepository.findByUserId(2L)).thenReturn(List.of());

        List<ProjectSummaryResponse> result = approvalService.getSummary(2L, "daily");

        assertTrue(result.isEmpty());
    }

    @Test
    void getSummary_defaultPeriod_shouldUseDaily() {
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of(sampleProject()));
        when(projectMemberRepository.findByUserId(2L)).thenReturn(List.of());

        LocalDate today = LocalDate.now();
        when(timeEntryRepository.findByProjectIdInAndEntryDateBetweenOrderByProjectIdAscUser_IdAsc(
                List.of(1L), today, today)).thenReturn(List.of());

        List<ProjectSummaryResponse> result = approvalService.getSummary(2L, "unknown");

        assertTrue(result.isEmpty());
    }

    @Test
    void getSummary_shouldGroupMultipleUsersInProject() {
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of(sampleProject()));
        when(projectMemberRepository.findByUserId(2L)).thenReturn(List.of());

        LocalDate today = LocalDate.now();
        TimeEntry e1 = sampleEntry(1L, 1L, 1L, "PENDING", 480, today);
        TimeEntry e2 = sampleEntry(2L, 3L, 1L, "APPROVED", 240, today);
        when(timeEntryRepository.findByProjectIdInAndEntryDateBetweenOrderByProjectIdAscUser_IdAsc(
                List.of(1L), today, today)).thenReturn(List.of(e1, e2));

        List<ProjectSummaryResponse> result = approvalService.getSummary(2L, "daily");

        assertEquals(1, result.size());
        List<TeamMemberBreakdown> members = result.get(0).getMembers();
        assertEquals(2, members.size());
    }

    // --- getPendingEntries ---

    @Test
    void getPendingEntries_shouldGroupByUser() {
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of(sampleProject()));
        when(projectMemberRepository.findByUserId(2L)).thenReturn(List.of());

        LocalDate today = LocalDate.now();
        TimeEntry e1 = sampleEntry(1L, 1L, 1L, "PENDING", 480, today);
        TimeEntry e2 = sampleEntry(2L, 1L, 1L, "PENDING", 240, today);
        when(timeEntryRepository.findByProjectIdInAndStatusOrderByUser_IdAscEntryDateAsc(
                List.of(1L), "PENDING")).thenReturn(List.of(e1, e2));

        List<PendingEntryGroup> result = approvalService.getPendingEntries(2L);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getEntries().size());
    }

    @Test
    void getPendingEntries_noManagedProjects_shouldReturnEmpty() {
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of());
        when(projectMemberRepository.findByUserId(2L)).thenReturn(List.of());

        List<PendingEntryGroup> result = approvalService.getPendingEntries(2L);

        assertTrue(result.isEmpty());
    }

    // --- approveEntry ---

    @Test
    void approveEntry_shouldSetApprovedAndCreateAudit() {
        TimeEntry entry = sampleEntry(1L, 1L, 1L, "PENDING", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject()));
        when(userRepository.getReferenceById(2L)).thenReturn(pmUser());
        when(timeEntryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        approvalService.approveEntry(1L, 2L);

        assertEquals("APPROVED", entry.getStatus());
        verify(approvalRepository).save(any(Approval.class));
    }

    @Test
    void approveEntry_nonPending_shouldThrow() {
        TimeEntry entry = sampleEntry(1L, 1L, 1L, "APPROVED", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        assertThrows(ConflictException.class, () -> approvalService.approveEntry(1L, 2L));
    }

    @Test
    void approveEntry_notAuthorized_shouldThrow() {
        TimeEntry entry = sampleEntry(1L, 1L, 1L, "PENDING", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject()));
        when(projectMemberRepository.findByProjectIdAndUserId(1L, 3L)).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> approvalService.approveEntry(1L, 3L));
    }

    // --- rejectEntry ---

    @Test
    void rejectEntry_shouldSetRejectedWithCommentAndCreateAudit() {
        TimeEntry entry = sampleEntry(1L, 1L, 1L, "PENDING", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject()));
        when(userRepository.getReferenceById(2L)).thenReturn(pmUser());
        when(timeEntryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        approvalService.rejectEntry(1L, 2L, "Insufficient details");

        assertEquals("REJECTED", entry.getStatus());
        assertEquals("Insufficient details", entry.getRejectionReason());
        verify(approvalRepository).save(any(Approval.class));
    }

    @Test
    void rejectEntry_nonPending_shouldThrow() {
        TimeEntry entry = sampleEntry(1L, 1L, 1L, "APPROVED", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        assertThrows(ConflictException.class, () -> approvalService.rejectEntry(1L, 2L, "nope"));
    }

    @Test
    void rejectEntry_notAuthorized_shouldThrow() {
        TimeEntry entry = sampleEntry(1L, 1L, 1L, "PENDING", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject()));
        when(projectMemberRepository.findByProjectIdAndUserId(1L, 3L)).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> approvalService.rejectEntry(1L, 3L, "nope"));
    }

    // --- Edge cases ---

    @Test
    void isUserProjectManager_notPmNorMember_shouldThrow() {
        when(projectRepository.findById(99L)).thenReturn(Optional.of(sampleProject()));
        when(projectMemberRepository.findByProjectIdAndUserId(99L, 3L)).thenReturn(Optional.empty());
        TimeEntry entry = sampleEntry(1L, 1L, 99L, "PENDING", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        assertThrows(AccessDeniedException.class, () -> approvalService.approveEntry(1L, 3L));
    }

    @Test
    void approveEntry_missingEntry_shouldThrow() {
        when(timeEntryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> approvalService.approveEntry(99L, 2L));
    }

    @Test
    void getManagedProjectIds_shouldIncludeProjectMemberPM() {
        User pm = pmUser();
        Project project = sampleProject();
        project.setPmUser(null);
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of());
        ProjectMember pmMember = new ProjectMember();
        pmMember.setProject(project);
        pmMember.setRoleInProject("PM");
        when(projectMemberRepository.findByUserId(2L)).thenReturn(List.of(pmMember));

        // call a method that triggers getManagedProjectIds internally via getPendingEntries
        when(timeEntryRepository.findByProjectIdInAndStatusOrderByUser_IdAscEntryDateAsc(
                List.of(1L), "PENDING")).thenReturn(List.of());

        List<PendingEntryGroup> result = approvalService.getPendingEntries(2L);
        assertTrue(result.isEmpty());
    }

    // --- overrideEntry ---

    @Test
    void overrideEntry_shouldUpdateDurationAndNoteAndCreateAudit() {
        TimeEntry entry = sampleEntry(1L, 1L, 1L, "APPROVED", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(userRepository.getReferenceById(2L)).thenReturn(pmUser());
        when(timeEntryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OverrideRequest request = new OverrideRequest(240, "Corrected note", "PMO corrected hours");
        approvalService.overrideEntry(1L, 2L, request);

        assertEquals(240, entry.getDurationMinutes().intValue());
        assertEquals("Corrected note", entry.getNote());
        verify(approvalRepository).save(argThat(a ->
                "OVERRIDE".equals(a.getAction()) && "PMO corrected hours".equals(a.getComment())));
    }

    @Test
    void overrideEntry_nonApproved_shouldThrow() {
        TimeEntry entry = sampleEntry(1L, 1L, 1L, "PENDING", 480, LocalDate.now());
        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        OverrideRequest request = new OverrideRequest(240, null, "Override attempt");
        assertThrows(ConflictException.class, () -> approvalService.overrideEntry(1L, 2L, request));
    }

    @Test
    void overrideEntry_missingEntry_shouldThrow() {
        when(timeEntryRepository.findById(99L)).thenReturn(Optional.empty());
        OverrideRequest request = new OverrideRequest(240, null, "Override");
        assertThrows(ResourceNotFoundException.class, () -> approvalService.overrideEntry(99L, 2L, request));
    }
}
