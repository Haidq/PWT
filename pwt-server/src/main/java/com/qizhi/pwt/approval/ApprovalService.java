package com.qizhi.pwt.approval;

import com.qizhi.pwt.approval.dto.PendingEntryGroup;
import com.qizhi.pwt.approval.dto.PendingEntryResponse;
import com.qizhi.pwt.approval.dto.OverrideRequest;
import com.qizhi.pwt.approval.dto.ProjectSummaryResponse;
import com.qizhi.pwt.approval.dto.TeamMemberBreakdown;
import com.qizhi.pwt.approval.model.Approval;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.projectmember.ProjectMemberRepository;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.timeentry.model.TimeEntry;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Service
public class ApprovalService {

    private final TimeEntryRepository timeEntryRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;

    public ApprovalService(TimeEntryRepository timeEntryRepository,
                           ProjectRepository projectRepository,
                           ProjectMemberRepository projectMemberRepository,
                           UserRepository userRepository,
                           ApprovalRepository approvalRepository) {
        this.timeEntryRepository = timeEntryRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.approvalRepository = approvalRepository;
    }

    @Transactional(readOnly = true)
    public List<PendingEntryGroup> getPendingEntries(Long pmUserId) {
        List<Long> managedProjectIds = getManagedProjectIds(pmUserId);

        if (managedProjectIds.isEmpty()) {
            return List.of();
        }

        List<TimeEntry> pendingEntries = timeEntryRepository
                .findByProjectIdInAndStatusOrderByUser_IdAscEntryDateAsc(managedProjectIds, "PENDING");

        // Build user map to avoid O(N*M) lookups
        Map<Long, User> userMap = new LinkedHashMap<>();
        for (TimeEntry entry : pendingEntries) {
            userMap.putIfAbsent(entry.getUser().getId(), entry.getUser());
        }

        Map<Long, List<PendingEntryResponse>> grouped = new LinkedHashMap<>();
        for (TimeEntry entry : pendingEntries) {
            Long userId = entry.getUser().getId();
            grouped.computeIfAbsent(userId, k -> new ArrayList<>())
                    .add(toPendingResponse(entry));
        }

        return grouped.entrySet().stream()
                .map(entry -> {
                    User user = userMap.get(entry.getKey());
                    return new PendingEntryGroup(
                            entry.getKey(),
                            user != null ? user.getDisplayName() : "Unknown",
                            entry.getValue()
                    );
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getSummary(Long pmUserId, String period) {
        List<Long> managedProjectIds = getManagedProjectIds(pmUserId);

        if (managedProjectIds.isEmpty()) {
            return List.of();
        }

        LocalDate today = LocalDate.now();
        LocalDate periodStart;
        LocalDate periodEnd;

        if ("weekly".equalsIgnoreCase(period)) {
            periodStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            periodEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        } else {
            // daily (default)
            periodStart = today;
            periodEnd = today;
        }

        List<TimeEntry> entries = timeEntryRepository
                .findByProjectIdInAndEntryDateBetweenOrderByProjectIdAscUser_IdAsc(
                        managedProjectIds, periodStart, periodEnd);

        // Group by project
        Map<Long, List<TimeEntry>> byProject = entries.stream()
                .collect(Collectors.groupingBy(e -> e.getProject().getId(), LinkedHashMap::new, Collectors.toList()));

        // For weekly, also get previous week totals per project
        Map<Long, Integer> previousWeekTotals = new java.util.HashMap<>();
        if ("weekly".equalsIgnoreCase(period)) {
            LocalDate prevWeekStart = periodStart.minusDays(7);
            LocalDate prevWeekEnd = periodEnd.minusDays(7);
            List<TimeEntry> prevEntries = timeEntryRepository
                    .findByProjectIdInAndEntryDateBetweenOrderByProjectIdAscUser_IdAsc(
                            managedProjectIds, prevWeekStart, prevWeekEnd);
            for (TimeEntry e : prevEntries) {
                Long pid = e.getProject().getId();
                previousWeekTotals.merge(pid, e.getDurationMinutes(), Integer::sum);
            }
        }

        List<ProjectSummaryResponse> summaries = new ArrayList<>();
        for (Map.Entry<Long, List<TimeEntry>> projectGroup : byProject.entrySet()) {
            List<TimeEntry> projectEntries = projectGroup.getValue();
            TimeEntry first = projectEntries.get(0);
            var project = first.getProject();

            // Member breakdown within this project
            Map<Long, List<TimeEntry>> byUser = projectEntries.stream()
                    .collect(Collectors.groupingBy(e -> e.getUser().getId(), LinkedHashMap::new, Collectors.toList()));

            List<TeamMemberBreakdown> members = new ArrayList<>();
            int projectTotalMinutes = 0;
            long projectPending = 0;
            long projectApproved = 0;
            long projectRejected = 0;

            for (Map.Entry<Long, List<TimeEntry>> userGroup : byUser.entrySet()) {
                List<TimeEntry> userEntries = userGroup.getValue();
                int userMinutes = 0;
                long userPending = 0;
                long userApproved = 0;
                long userRejected = 0;

                for (TimeEntry e : userEntries) {
                    userMinutes += e.getDurationMinutes();
                    switch (e.getStatus()) {
                        case "APPROVED" -> userApproved++;
                        case "REJECTED" -> userRejected++;
                        default -> userPending++;
                    }
                }

                members.add(new TeamMemberBreakdown(
                        userGroup.getKey(),
                        userEntries.get(0).getUser().getDisplayName(),
                        userMinutes, userPending, userApproved, userRejected
                ));

                projectTotalMinutes += userMinutes;
                projectPending += userPending;
                projectApproved += userApproved;
                projectRejected += userRejected;
            }

            Integer prevWeekTotal = previousWeekTotals.get(project.getId());
            summaries.add(new ProjectSummaryResponse(
                    project.getId(), project.getName(), project.getCode(),
                    projectTotalMinutes, projectPending, projectApproved, projectRejected,
                    members, prevWeekTotal
            ));
        }

        return summaries;
    }

    @Transactional
    public PendingEntryResponse approveEntry(Long entryId, Long pmUserId) {
        TimeEntry entry = timeEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("TimeEntry", entryId));

        if (!"PENDING".equals(entry.getStatus())) {
            throw new ConflictException("Entry is already " + entry.getStatus().toLowerCase());
        }

        if (!isUserProjectManager(entry.getProject().getId(), pmUserId)) {
            throw new AccessDeniedException("You are not authorized to approve entries for this project");
        }

        entry.setStatus("APPROVED");
        entry = timeEntryRepository.save(entry);

        User pm = userRepository.getReferenceById(pmUserId);
        approvalRepository.save(new Approval(entry, "APPROVE", pm, null));

        return toPendingResponse(entry);
    }

    @Transactional
    public PendingEntryResponse rejectEntry(Long entryId, Long pmUserId, String comment) {
        TimeEntry entry = timeEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("TimeEntry", entryId));

        if (!"PENDING".equals(entry.getStatus())) {
            throw new ConflictException("Entry is already " + entry.getStatus().toLowerCase());
        }

        if (!isUserProjectManager(entry.getProject().getId(), pmUserId)) {
            throw new AccessDeniedException("You are not authorized to reject entries for this project");
        }

        entry.setStatus("REJECTED");
        entry.setRejectionReason(comment);
        entry = timeEntryRepository.save(entry);

        User pm = userRepository.getReferenceById(pmUserId);
        approvalRepository.save(new Approval(entry, "REJECT", pm, comment));

        return toPendingResponse(entry);
    }

    @Transactional
    public PendingEntryResponse overrideEntry(Long entryId, Long pmoUserId, OverrideRequest request) {
        TimeEntry entry = timeEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("TimeEntry", entryId));

        if (!"APPROVED".equals(entry.getStatus())) {
            throw new ConflictException("Only approved entries can be overridden");
        }

        if (request.getCorrectedDurationMinutes() != null) {
            entry.setDurationMinutes(request.getCorrectedDurationMinutes());
        }
        if (request.getCorrectedNote() != null) {
            entry.setNote(request.getCorrectedNote());
        }
        entry = timeEntryRepository.save(entry);

        User pmo = userRepository.getReferenceById(pmoUserId);
        approvalRepository.save(new Approval(entry, "OVERRIDE", pmo, request.getAuditNote()));

        return toPendingResponse(entry);
    }

    public List<Long> getManagedProjectIds(Long userId) {
        List<Project> projectsAsPm = projectRepository.findByPmUserIdAndStatus(userId, "active");
        List<Long> projectIds = projectsAsPm.stream()
                .map(Project::getId)
                .collect(Collectors.toList());

        projectMemberRepository.findByUserId(userId).stream()
                .filter(pm -> "PM".equals(pm.getRoleInProject()))
                .filter(pm -> "active".equals(pm.getProject().getStatus()))
                .map(pm -> pm.getProject().getId())
                .forEach(id -> {
                    if (!projectIds.contains(id)) {
                        projectIds.add(id);
                    }
                });

        return projectIds;
    }

    private boolean isUserProjectManager(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        if (project.getPmUser() != null && project.getPmUser().getId().equals(userId)) {
            return true;
        }
        return projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .map(m -> "PM".equals(m.getRoleInProject()))
                .orElse(false);
    }

    private PendingEntryResponse toPendingResponse(TimeEntry entry) {
        return new PendingEntryResponse(
                entry.getId(),
                entry.getProject().getId(),
                entry.getProject().getName(),
                entry.getEntryDate(),
                entry.getDurationMinutes(),
                entry.getNote(),
                entry.getStatus(),
                entry.getSubmissionTimestamp(),
                entry.getOriginalEntryDate()
        );
    }
}
