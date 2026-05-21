package com.qizhi.pwt.timeentry;

import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.timeentry.dto.TimeEntryRequest;
import com.qizhi.pwt.timeentry.dto.TimeEntryResponse;
import com.qizhi.pwt.timeentry.dto.TimeEntryUpdateRequest;
import com.qizhi.pwt.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "Time Entries", description = "Time entry management for Team Members")
@Validated
public class TimeEntryController {

    private final TimeEntryService timeEntryService;
    private final UserRepository userRepository;

    public TimeEntryController(TimeEntryService timeEntryService, UserRepository userRepository) {
        this.timeEntryService = timeEntryService;
        this.userRepository = userRepository;
    }

    @PostMapping("/api/v1/time-entries")
    @PreAuthorize("hasRole('TEAM_MEMBER') or hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Create a time entry", description = "Log working hours for a project")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Entry created"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "403", description = "Not assigned to project")
    })
    public ResponseEntity<TimeEntryResponse> create(
            @Valid @RequestBody TimeEntryRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        TimeEntryResponse response = timeEntryService.create(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/v1/time-entries")
    @PreAuthorize("hasRole('TEAM_MEMBER') or hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Get time entries for a date",
               description = "Returns entries for the authenticated user filtered by date and optionally by status")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of entries")
    })
    public ResponseEntity<List<TimeEntryResponse>> getEntries(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entryDate,
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        List<TimeEntryResponse> entries = timeEntryService.getEntriesByDate(entryDate, currentUserId, status);
        return ResponseEntity.ok(entries);
    }

    @GetMapping("/api/v1/me/entries")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's entries by status",
               description = "Returns entries for the authenticated user filtered by status (e.g. REJECTED)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of entries")
    })
    public ResponseEntity<List<TimeEntryResponse>> getMyEntries(
            @RequestParam String status,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        List<TimeEntryResponse> entries = timeEntryService.getEntriesByStatus(currentUserId, status);
        return ResponseEntity.ok(entries);
    }

    @PostMapping("/api/v1/time-entries/{id}/resubmit")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Resubmit a rejected entry", description = "Resets a rejected entry back to PENDING for re-approval")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entry resubmitted"),
        @ApiResponse(responseCode = "409", description = "Entry is not in REJECTED status")
    })
    public ResponseEntity<TimeEntryResponse> resubmit(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        TimeEntryResponse response = timeEntryService.resubmit(id, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/v1/time-entries/{id}")
    @PreAuthorize("hasRole('TEAM_MEMBER') or hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Update a time entry", description = "Update duration or note of a pending/rejected entry")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entry updated"),
        @ApiResponse(responseCode = "409", description = "Cannot modify an approved entry")
    })
    public ResponseEntity<TimeEntryResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TimeEntryUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        TimeEntryResponse response = timeEntryService.update(id, request, currentUserId);
        return ResponseEntity.ok(response);
    }

    private Long getCurrentUserId(UserDetails userDetails) {
        var user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", userDetails.getUsername()));
        return user.getId();
    }
}
