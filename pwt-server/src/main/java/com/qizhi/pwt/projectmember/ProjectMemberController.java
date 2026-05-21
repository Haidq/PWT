package com.qizhi.pwt.projectmember;

import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.dto.ProjectResponse;
import com.qizhi.pwt.projectmember.dto.AddMemberRequest;
import com.qizhi.pwt.projectmember.dto.ManagedProjectResponse;
import com.qizhi.pwt.projectmember.dto.ProjectMemberResponse;
import com.qizhi.pwt.projectmember.dto.UserProjectResponse;
import com.qizhi.pwt.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "Project Members", description = "Project team member management and project visibility endpoints")
@Validated
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;
    private final UserRepository userRepository;

    public ProjectMemberController(ProjectMemberService projectMemberService, UserRepository userRepository) {
        this.projectMemberService = projectMemberService;
        this.userRepository = userRepository;
    }

    @PostMapping("/api/v1/projects/{projectId}/members")
    @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Add team member to project", description = "Adds a user as a team member to a project. Only the project PM can manage members.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Member added successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error or duplicate member"),
        @ApiResponse(responseCode = "403", description = "Forbidden — not authorized to manage members"),
        @ApiResponse(responseCode = "404", description = "Project or user not found")
    })
    public ResponseEntity<ProjectMemberResponse> addMember(
            @PathVariable @Min(1) Long projectId,
            @Valid @RequestBody AddMemberRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        ProjectMemberResponse response = projectMemberService.addMember(projectId, request.getUserId(), currentUserId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/api/v1/projects/{projectId}/members/{userId}")
    @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Remove team member from project", description = "Removes a user from a project. If the last PM is removed, the project PM is reassigned to the removing user.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Last PM removed and project PM reassigned"),
        @ApiResponse(responseCode = "204", description = "Member removed successfully"),
        @ApiResponse(responseCode = "403", description = "Forbidden — not authorized to manage members"),
        @ApiResponse(responseCode = "404", description = "Project or member not found")
    })
    public ResponseEntity<?> removeMember(
            @PathVariable @Min(1) Long projectId,
            @PathVariable @Min(1) Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        Optional<ProjectResponse> result = projectMemberService.removeMember(projectId, userId, currentUserId);
        return result.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/api/v1/projects/managed")
    @PreAuthorize("hasRole('PM') or hasRole('PMO')")
    @Operation(summary = "Get managed projects with team members", description = "Returns all projects where the current user is the PM, including team member lists.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of managed projects with members"),
        @ApiResponse(responseCode = "403", description = "Forbidden — not a PM or PMO")
    })
    public ResponseEntity<List<ManagedProjectResponse>> getManagedProjects(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(projectMemberService.getManagedProjects(currentUserId));
    }

    @GetMapping("/api/v1/me/projects")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get assigned projects for current user", description = "Returns all active projects the current user is assigned to as a team member.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of assigned projects")
    })
    public ResponseEntity<List<UserProjectResponse>> getMyProjects(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(projectMemberService.getMyProjects(currentUserId));
    }

    private Long getCurrentUserId(UserDetails userDetails) {
        var user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", userDetails.getUsername()));
        return user.getId();
    }
}
