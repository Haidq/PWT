package com.qizhi.pwt.approval;

import com.qizhi.pwt.approval.dto.OverrideRequest;
import com.qizhi.pwt.approval.dto.PendingEntryGroup;
import com.qizhi.pwt.approval.dto.PendingEntryResponse;
import com.qizhi.pwt.approval.dto.ProjectSummaryResponse;
import com.qizhi.pwt.approval.dto.RejectRequest;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Approvals", description = "PM approval and rejection of time entries")
public class ApprovalController {

    private final ApprovalService approvalService;
    private final UserRepository userRepository;

    public ApprovalController(ApprovalService approvalService, UserRepository userRepository) {
        this.approvalService = approvalService;
        this.userRepository = userRepository;
    }

    @GetMapping("/api/v1/projects/managed/entries/pending")
    @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Get pending entries",
               description = "Returns pending time entries grouped by team member for projects the PM manages")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Grouped pending entries")
    })
    public ResponseEntity<List<PendingEntryGroup>> getPendingEntries(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        List<PendingEntryGroup> groups = approvalService.getPendingEntries(currentUserId);
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/api/v1/projects/managed/summary")
    @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Get summary", description = "Returns time entry summary grouped by project for the current period")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Summary data")
    })
    public ResponseEntity<List<ProjectSummaryResponse>> getSummary(
            @RequestParam(defaultValue = "daily") String period,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(approvalService.getSummary(currentUserId, period));
    }

    @PostMapping("/api/v1/time-entries/{id}/approve")
    @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Approve a time entry", description = "Approve a pending time entry")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entry approved"),
        @ApiResponse(responseCode = "409", description = "Entry is already approved/rejected"),
        @ApiResponse(responseCode = "403", description = "Not authorized for this project")
    })
    public ResponseEntity<PendingEntryResponse> approve(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        PendingEntryResponse response = approvalService.approveEntry(id, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/v1/time-entries/{id}/reject")
    @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Reject a time entry", description = "Reject a pending time entry with a comment")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entry rejected"),
        @ApiResponse(responseCode = "400", description = "Rejection comment is required"),
        @ApiResponse(responseCode = "409", description = "Entry is already approved/rejected"),
        @ApiResponse(responseCode = "403", description = "Not authorized for this project")
    })
    public ResponseEntity<PendingEntryResponse> reject(
            @PathVariable Long id,
            @Valid @RequestBody RejectRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        PendingEntryResponse response = approvalService.rejectEntry(id, currentUserId, request.getComment());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/v1/time-entries/{id}/override")
    @PreAuthorize("hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Override an approved entry", description = "PMO can override duration/note on an approved entry with an audit note")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entry overridden"),
        @ApiResponse(responseCode = "409", description = "Entry is not in APPROVED status")
    })
    public ResponseEntity<PendingEntryResponse> overrideEntry(
            @PathVariable Long id,
            @Valid @RequestBody OverrideRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        PendingEntryResponse response = approvalService.overrideEntry(id, currentUserId, request);
        return ResponseEntity.ok(response);
    }

    private Long getCurrentUserId(UserDetails userDetails) {
        var user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", userDetails.getUsername()));
        return user.getId();
    }
}
