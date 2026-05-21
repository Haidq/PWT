package com.qizhi.pwt.admin;

import com.qizhi.pwt.admin.dto.AdminSummaryResponse;
import com.qizhi.pwt.approval.ApprovalRepository;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.timeentry.dto.TimeEntryResponse;
import com.qizhi.pwt.timeentry.model.TimeEntry;
import com.qizhi.pwt.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final ApprovalRepository approvalRepository;

    public AdminService(UserRepository userRepository, ProjectRepository projectRepository,
                        TimeEntryRepository timeEntryRepository, ApprovalRepository approvalRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.timeEntryRepository = timeEntryRepository;
        this.approvalRepository = approvalRepository;
    }

    @Transactional(readOnly = true)
    public AdminSummaryResponse getSummary() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByActive(true);
        long activeProjects = projectRepository.countByStatus("active");
        long entriesToday = timeEntryRepository.countByEntryDate(LocalDate.now());
        long pendingApprovals = approvalRepository.countByAction("PENDING");
        return new AdminSummaryResponse(totalUsers, activeUsers, activeProjects, entriesToday, pendingApprovals);
    }

    @Transactional(readOnly = true)
    public List<TimeEntryResponse> getEntries(Long projectId, Long userId, LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom == null) dateFrom = LocalDate.now().minusDays(90);
        if (dateTo == null) dateTo = LocalDate.now();

        List<TimeEntry> entries;
        if (projectId != null && userId != null) {
            entries = timeEntryRepository.findByProjectIdAndUserIdAndEntryDateBetween(projectId, userId, dateFrom, dateTo);
        } else if (projectId != null) {
            entries = timeEntryRepository.findByProjectIdAndEntryDateBetween(projectId, dateFrom, dateTo);
        } else if (userId != null) {
            entries = timeEntryRepository.findByUserIdAndEntryDateBetween(userId, dateFrom, dateTo);
        } else {
            entries = timeEntryRepository.findByEntryDateBetween(dateFrom, dateTo);
        }

        return entries.stream().map(this::toTimeEntryResponse).toList();
    }

    private TimeEntryResponse toTimeEntryResponse(TimeEntry entry) {
        TimeEntryResponse resp = new TimeEntryResponse(
                entry.getId(),
                entry.getProject().getId(),
                entry.getProject().getName(),
                entry.getEntryDate(),
                entry.getDurationMinutes(),
                entry.getNote(),
                entry.getStatus(),
                entry.getSubmissionTimestamp(),
                entry.getOriginalEntryDate(),
                entry.getCreatedAt()
        );
        resp.setUserId(entry.getUser().getId());
        resp.setUserName(entry.getUser().getDisplayName());
        return resp;
    }
}
