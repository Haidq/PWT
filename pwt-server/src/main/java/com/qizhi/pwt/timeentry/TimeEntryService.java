package com.qizhi.pwt.timeentry;

import com.qizhi.pwt.approval.ApprovalRepository;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TimeEntryService {

    private final TimeEntryRepository timeEntryRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ApprovalRepository approvalRepository;

    public TimeEntryService(TimeEntryRepository timeEntryRepository,
                            ProjectRepository projectRepository,
                            UserRepository userRepository,
                            ProjectMemberRepository projectMemberRepository,
                            ApprovalRepository approvalRepository) {
        this.timeEntryRepository = timeEntryRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.approvalRepository = approvalRepository;
    }

    @Transactional
    public TimeEntryResponse create(TimeEntryRequest request, Long currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserId));

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", request.getProjectId()));

        if (!projectMemberRepository.existsByProjectIdAndUserId(request.getProjectId(), currentUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "User is not assigned to this project");
        }

        // Defensive check: validate duration > 0 (beyond Jakarta @Min)
        if (request.getDurationMinutes() == null || request.getDurationMinutes() <= 0) {
            throw new IllegalArgumentException("Duration must be greater than 0");
        }

        TimeEntry entry = new TimeEntry(
                user,
                project,
                request.getEntryDate(),
                request.getDurationMinutes(),
                request.getNote(),
                "PENDING",
                request.getEntryDate()
        );

        try {
            entry = timeEntryRepository.save(entry);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Time entry could not be created due to a conflict");
        }

        return toResponse(entry);
    }

    @Transactional
    public TimeEntryResponse update(Long id, TimeEntryUpdateRequest request, Long currentUserId) {
        TimeEntry entry = timeEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TimeEntry", id));

        if (!entry.getUser().getId().equals(currentUserId)) {
            throw new ResourceNotFoundException("TimeEntry", id);
        }

        if ("APPROVED".equals(entry.getStatus())) {
            throw new ConflictException("Cannot modify an approved entry");
        }

        if (request.getDurationMinutes() != null) {
            entry.setDurationMinutes(request.getDurationMinutes());
        }
        if (request.getNote() != null) {
            entry.setNote(request.getNote());
        }

        entry = timeEntryRepository.save(entry);
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public List<TimeEntryResponse> getEntriesByDate(LocalDate entryDate, Long currentUserId) {
        return getEntriesByDate(entryDate, currentUserId, null);
    }

    @Transactional(readOnly = true)
    public List<TimeEntryResponse> getEntriesByDate(LocalDate entryDate, Long currentUserId, String status) {
        List<TimeEntry> entries;
        if (status != null && !status.isBlank()) {
            entries = timeEntryRepository.findByUserIdAndEntryDateAndStatusOrderByCreatedAtAsc(
                    currentUserId, entryDate, status);
        } else {
            entries = timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(currentUserId, entryDate);
        }

        return entries.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimeEntryResponse> getEntriesByStatus(Long userId, String status) {
        List<TimeEntry> entries = timeEntryRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status);
        if ("REJECTED".equalsIgnoreCase(status)) {
            return entries.stream()
                    .map(this::toRejectedResponse)
                    .collect(Collectors.toList());
        }
        return entries.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TimeEntryResponse resubmit(Long entryId, Long userId) {
        TimeEntry entry = timeEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("TimeEntry", entryId));

        if (!entry.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("TimeEntry", entryId);
        }

        if (!"REJECTED".equals(entry.getStatus())) {
            throw new ConflictException("Only rejected entries can be resubmitted");
        }

        entry.setStatus("PENDING");
        entry.setRejectionReason(null);
        entry.setSubmissionTimestamp(Instant.now());
        entry = timeEntryRepository.save(entry);

        return toResponse(entry);
    }

    private TimeEntryResponse toRejectedResponse(TimeEntry entry) {
        String pmName = null;
        if (entry.getRejectionReason() != null) {
            pmName = approvalRepository.findTopByTimeEntryIdAndActionOrderByCreatedAtDesc(entry.getId(), "REJECT")
                    .map(a -> a.getActor().getDisplayName())
                    .orElse(null);
        }
        return new TimeEntryResponse(
                entry.getId(),
                entry.getProject().getId(),
                entry.getProject().getName(),
                entry.getEntryDate(),
                entry.getDurationMinutes(),
                entry.getNote(),
                entry.getStatus(),
                entry.getSubmissionTimestamp(),
                entry.getOriginalEntryDate(),
                entry.getCreatedAt(),
                entry.getRejectionReason(),
                pmName
        );
    }

    private TimeEntryResponse toResponse(TimeEntry entry) {
        return new TimeEntryResponse(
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
    }
}
