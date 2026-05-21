package com.qizhi.pwt.timeentry;

import com.qizhi.pwt.approval.ApprovalRepository;
import com.qizhi.pwt.approval.model.Approval;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.projectmember.ProjectMemberRepository;
import com.qizhi.pwt.timeentry.dto.TimeEntryRequest;
import com.qizhi.pwt.timeentry.dto.TimeEntryResponse;
import com.qizhi.pwt.timeentry.dto.TimeEntryUpdateRequest;
import com.qizhi.pwt.timeentry.model.TimeEntry;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeEntryServiceTest {

    @Mock
    private TimeEntryRepository timeEntryRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private ApprovalRepository approvalRepository;

    private TimeEntryService timeEntryService;
    private final AtomicLong counter = new AtomicLong(1);

    @BeforeEach
    void setUp() {
        timeEntryService = new TimeEntryService(
                timeEntryRepository, projectRepository, userRepository, projectMemberRepository, approvalRepository);
    }

    private User sampleUser() {
        User u = new User("member", "m@test.com", "hash", "Team Member", Role.TEAM_MEMBER);
        u.setId(1L);
        u.setActive(true);
        return u;
    }

    private Project sampleProject() {
        Project p = new Project("Test Project", "T-001", "A test project");
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(2L);
        p.setPmUser(pmUser);
        p.setId(1L);
        return p;
    }

    private TimeEntryRequest sampleRequest() {
        return new TimeEntryRequest(1L, LocalDate.of(2026, 5, 18), 480, "Worked on API integration");
    }

    @Test
    void create_shouldSucceed() {
        User user = sampleUser();
        Project project = sampleProject();
        TimeEntryRequest request = sampleRequest();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.existsByProjectIdAndUserId(1L, 1L)).thenReturn(true);
        when(timeEntryRepository.save(any(TimeEntry.class))).thenAnswer(inv -> {
            TimeEntry entry = inv.getArgument(0);
            entry.setId(1L);
            entry.setSubmissionTimestamp(Instant.now());
            return entry;
        });

        TimeEntryResponse response = timeEntryService.create(request, 1L);

        assertNotNull(response);
        assertEquals(1L, response.getProjectId());
        assertEquals("Test Project", response.getProjectName());
        assertEquals(480, response.getDurationMinutes());
        assertEquals("PENDING", response.getStatus());
        assertEquals(LocalDate.of(2026, 5, 18), response.getEntryDate());
        assertEquals(LocalDate.of(2026, 5, 18), response.getOriginalEntryDate());
    }

    @Test
    void create_shouldThrowWhenUserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> timeEntryService.create(sampleRequest(), 999L));
    }

    @Test
    void create_shouldThrowWhenProjectNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser()));
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        TimeEntryRequest request = new TimeEntryRequest(999L, LocalDate.of(2026, 5, 18), 480, null);

        assertThrows(ResourceNotFoundException.class,
                () -> timeEntryService.create(request, 1L));
    }

    @Test
    void create_shouldThrowWhenNotAssignedToProject() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser()));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject()));
        when(projectMemberRepository.existsByProjectIdAndUserId(1L, 1L)).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> timeEntryService.create(sampleRequest(), 1L));
    }

    @Test
    void create_shouldAllowMultipleEntriesPerProjectPerDay() {
        User user = sampleUser();
        Project project = sampleProject();
        TimeEntryRequest request = sampleRequest();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.existsByProjectIdAndUserId(1L, 1L)).thenReturn(true);
        when(timeEntryRepository.save(any(TimeEntry.class))).thenAnswer(inv -> {
            TimeEntry entry = inv.getArgument(0);
            entry.setId(counter.incrementAndGet());
            entry.setSubmissionTimestamp(Instant.now());
            return entry;
        });

        TimeEntryResponse first = timeEntryService.create(request, 1L);
        assertNotNull(first);
        assertEquals(480, first.getDurationMinutes());

        TimeEntryRequest secondRequest = new TimeEntryRequest(1L, LocalDate.of(2026, 5, 18), 120, "Afternoon work");
        TimeEntryResponse second = timeEntryService.create(secondRequest, 1L);
        assertNotNull(second);
        assertEquals(120, second.getDurationMinutes());
    }

    @Test
    void create_shouldAllowMultipleEntriesForDifferentProjectsOnSameDay() {
        User user = sampleUser();
        Project project1 = sampleProject();
        Project project2 = new Project("Second Project", "S-002", "Another test project");
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(2L);
        project2.setPmUser(pmUser);
        project2.setId(2L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project1));
        when(projectRepository.findById(2L)).thenReturn(Optional.of(project2));
        when(projectMemberRepository.existsByProjectIdAndUserId(anyLong(), eq(1L))).thenReturn(true);
        when(timeEntryRepository.save(any(TimeEntry.class))).thenAnswer(inv -> {
            TimeEntry entry = inv.getArgument(0);
            entry.setId(counter.incrementAndGet());
            entry.setSubmissionTimestamp(Instant.now());
            return entry;
        });

        TimeEntryRequest request1 = new TimeEntryRequest(1L, LocalDate.of(2026, 5, 18), 240, "Morning on Project 1");
        TimeEntryResponse entry1 = timeEntryService.create(request1, 1L);
        assertNotNull(entry1);
        assertEquals(240, entry1.getDurationMinutes());
        assertEquals("Test Project", entry1.getProjectName());

        TimeEntryRequest request2 = new TimeEntryRequest(2L, LocalDate.of(2026, 5, 18), 300, "Afternoon on Project 2");
        TimeEntryResponse entry2 = timeEntryService.create(request2, 1L);
        assertNotNull(entry2);
        assertEquals(300, entry2.getDurationMinutes());
        assertEquals("Second Project", entry2.getProjectName());
    }

    @Test
    void create_shouldThrowConflictOnDataIntegrityViolation() {
        User user = sampleUser();
        Project project = sampleProject();
        TimeEntryRequest request = sampleRequest();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.existsByProjectIdAndUserId(1L, 1L)).thenReturn(true);
        when(timeEntryRepository.save(any(TimeEntry.class)))
                .thenThrow(new org.springframework.dao.DataIntegrityViolationException("constraint violation"));

        assertThrows(ConflictException.class,
                () -> timeEntryService.create(request, 1L));
    }

    @Test
    void getEntriesByDate_shouldReturnEntries() {
        User user = sampleUser();
        Project project = sampleProject();
        TimeEntry entry = new TimeEntry(user, project, LocalDate.of(2026, 5, 18), 480,
                "Worked on API integration", "PENDING", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now());

        when(timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(1L, LocalDate.of(2026, 5, 18)))
                .thenReturn(List.of(entry));

        List<TimeEntryResponse> results = timeEntryService.getEntriesByDate(LocalDate.of(2026, 5, 18), 1L);

        assertEquals(1, results.size());
        assertEquals("Test Project", results.get(0).getProjectName());
        assertEquals(480, results.get(0).getDurationMinutes());
    }

    @Test
    void getEntriesByDate_shouldReturnEmptyListWhenNoneExist() {
        when(timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(1L, LocalDate.of(2026, 5, 18)))
                .thenReturn(List.of());

        List<TimeEntryResponse> results = timeEntryService.getEntriesByDate(LocalDate.of(2026, 5, 18), 1L);

        assertTrue(results.isEmpty());
    }

    // --- Update tests ---

    @Test
    void update_shouldSucceedForPendingEntry() {
        User user = sampleUser();
        Project project = sampleProject();
        Instant submissionTs = Instant.now();

        TimeEntry entry = new TimeEntry(user, project, LocalDate.of(2026, 5, 18), 480,
                "Original note", "PENDING", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(submissionTs);

        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(timeEntryRepository.save(any(TimeEntry.class))).thenAnswer(inv -> inv.getArgument(0));

        TimeEntryUpdateRequest request = new TimeEntryUpdateRequest(240, "Updated note");
        TimeEntryResponse response = timeEntryService.update(1L, request, 1L);

        assertNotNull(response);
        assertEquals(240, response.getDurationMinutes());
        assertEquals("Updated note", response.getNote());
        assertEquals("PENDING", response.getStatus());
        assertEquals(submissionTs, response.getSubmissionTimestamp());
    }

    @Test
    void update_shouldThrowConflictForApprovedEntry() {
        User user = sampleUser();
        Project project = sampleProject();

        TimeEntry entry = new TimeEntry(user, project, LocalDate.of(2026, 5, 18), 480,
                "Approved entry", "APPROVED", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now());

        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        TimeEntryUpdateRequest request = new TimeEntryUpdateRequest(240, null);

        ConflictException ex = assertThrows(ConflictException.class,
                () -> timeEntryService.update(1L, request, 1L));
        assertEquals("Cannot modify an approved entry", ex.getMessage());
    }

    @Test
    void update_shouldSucceedForRejectedEntry_keepStatusRejected() {
        User user = sampleUser();
        Project project = sampleProject();

        TimeEntry entry = new TimeEntry(user, project, LocalDate.of(2026, 5, 18), 480,
                "Rejected entry", "REJECTED", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now());

        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(timeEntryRepository.save(any(TimeEntry.class))).thenAnswer(inv -> inv.getArgument(0));

        TimeEntryUpdateRequest request = new TimeEntryUpdateRequest(120, "Fixed note");
        TimeEntryResponse response = timeEntryService.update(1L, request, 1L);

        assertNotNull(response);
        assertEquals(120, response.getDurationMinutes());
        assertEquals("Fixed note", response.getNote());
        assertEquals("REJECTED", response.getStatus());
    }

    @Test
    void update_shouldThrowNotFoundForOtherUsersEntry() {
        User otherUser = new User("other", "o@test.com", "hash", "Other User", Role.TEAM_MEMBER);
        otherUser.setId(2L);
        Project project = sampleProject();

        TimeEntry entry = new TimeEntry(otherUser, project, LocalDate.of(2026, 5, 18), 480,
                "Other user's entry", "PENDING", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now());

        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        TimeEntryUpdateRequest request = new TimeEntryUpdateRequest(240, null);
        assertThrows(ResourceNotFoundException.class,
                () -> timeEntryService.update(1L, request, 1L));
    }

    @Test
    void update_shouldThrowNotFoundWhenEntryDoesNotExist() {
        when(timeEntryRepository.findById(999L)).thenReturn(Optional.empty());

        TimeEntryUpdateRequest request = new TimeEntryUpdateRequest(240, null);
        assertThrows(ResourceNotFoundException.class,
                () -> timeEntryService.update(999L, request, 1L));
    }

    @Test
    void getEntriesByDate_shouldFilterByStatus() {
        User user = sampleUser();
        Project project = sampleProject();
        LocalDate date = LocalDate.of(2026, 5, 18);

        TimeEntry pendingEntry = new TimeEntry(user, project, date, 240,
                "Morning", "PENDING", date);
        pendingEntry.setId(1L);
        pendingEntry.setSubmissionTimestamp(Instant.now());

        when(timeEntryRepository.findByUserIdAndEntryDateAndStatusOrderByCreatedAtAsc(1L, date, "PENDING"))
                .thenReturn(List.of(pendingEntry));

        List<TimeEntryResponse> results = timeEntryService.getEntriesByDate(date, 1L, "PENDING");

        assertEquals(1, results.size());
        assertEquals("PENDING", results.get(0).getStatus());
        assertEquals(240, results.get(0).getDurationMinutes());
    }

    @Test
    void getEntriesByStatus_shouldReturnRejectedEntriesWithPmName() {
        User user = sampleUser();
        Project project = sampleProject();
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(2L);

        TimeEntry entry = new TimeEntry(user, project, LocalDate.of(2026, 5, 18), 480,
                "Bad entry", "REJECTED", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now());
        entry.setRejectionReason("Insufficient details");

        when(timeEntryRepository.findByUserIdAndStatusOrderByCreatedAtDesc(1L, "REJECTED"))
                .thenReturn(List.of(entry));

        Approval rejectAction = new Approval(entry, "REJECT", pmUser, "Insufficient details");
        when(approvalRepository.findTopByTimeEntryIdAndActionOrderByCreatedAtDesc(1L, "REJECT"))
                .thenReturn(Optional.of(rejectAction));

        List<TimeEntryResponse> results = timeEntryService.getEntriesByStatus(1L, "REJECTED");

        assertEquals(1, results.size());
        assertEquals("REJECTED", results.get(0).getStatus());
        assertEquals("Insufficient details", results.get(0).getRejectionReason());
        assertEquals("PM User", results.get(0).getRejectedByPmName());
    }

    @Test
    void resubmit_shouldResetRejectedEntryToPending() {
        User user = sampleUser();
        Project project = sampleProject();
        TimeEntry entry = new TimeEntry(user, project, LocalDate.of(2026, 5, 18), 480,
                "Bad entry", "REJECTED", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now().minusSeconds(3600));
        entry.setRejectionReason("Insufficient details");

        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(timeEntryRepository.save(any(TimeEntry.class))).thenAnswer(inv -> inv.getArgument(0));

        TimeEntryResponse response = timeEntryService.resubmit(1L, 1L);

        assertEquals("PENDING", response.getStatus());
        assertNull(response.getRejectionReason());
        assertTrue(response.getSubmissionTimestamp().isAfter(Instant.now().minusSeconds(10)));
    }

    @Test
    void resubmit_shouldThrowWhenEntryNotRejected() {
        User user = sampleUser();
        Project project = sampleProject();
        TimeEntry entry = new TimeEntry(user, project, LocalDate.of(2026, 5, 18), 480,
                "Good entry", "APPROVED", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now());

        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        assertThrows(ConflictException.class, () -> timeEntryService.resubmit(1L, 1L));
    }

    @Test
    void resubmit_shouldThrowWhenNotOwnedByUser() {
        User otherUser = new User("other", "o@test.com", "hash", "Other", Role.TEAM_MEMBER);
        otherUser.setId(2L);
        Project project = sampleProject();
        TimeEntry entry = new TimeEntry(otherUser, project, LocalDate.of(2026, 5, 18), 480,
                "Other's entry", "REJECTED", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now());
        entry.setRejectionReason("Bad");

        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(entry));

        assertThrows(ResourceNotFoundException.class, () -> timeEntryService.resubmit(1L, 1L));
    }

    @Test
    void getEntriesByStatus_shouldReturnEmptyWhenNoneRejected() {
        when(timeEntryRepository.findByUserIdAndStatusOrderByCreatedAtDesc(1L, "REJECTED"))
                .thenReturn(List.of());

        List<TimeEntryResponse> results = timeEntryService.getEntriesByStatus(1L, "REJECTED");

        assertTrue(results.isEmpty());
    }

    @Test
    void getEntriesByStatus_nonRejected_shouldNotIncludePmName() {
        User user = sampleUser();
        Project project = sampleProject();

        TimeEntry entry = new TimeEntry(user, project, LocalDate.of(2026, 5, 18), 480,
                "Work", "PENDING", LocalDate.of(2026, 5, 18));
        entry.setId(1L);
        entry.setSubmissionTimestamp(Instant.now());

        when(timeEntryRepository.findByUserIdAndStatusOrderByCreatedAtDesc(1L, "PENDING"))
                .thenReturn(List.of(entry));

        List<TimeEntryResponse> results = timeEntryService.getEntriesByStatus(1L, "PENDING");

        assertEquals(1, results.size());
        assertNull(results.get(0).getRejectionReason());
        assertNull(results.get(0).getRejectedByPmName());
    }
}
