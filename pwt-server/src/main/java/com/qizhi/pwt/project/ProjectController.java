package com.qizhi.pwt.project;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.dto.AssignPmRequest;
import com.qizhi.pwt.project.dto.ProjectRequest;
import com.qizhi.pwt.project.dto.ProjectResponse;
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

@RestController
@RequestMapping("/api/v1/projects")
@Tag(name = "Projects", description = "Project management endpoints (PMO/Admin: create/update/deactivate/assign-pm, all authenticated: list)")
@Validated
public class ProjectController {

    private final ProjectService projectService;
    private final UserRepository userRepository;

    public ProjectController(ProjectService projectService, UserRepository userRepository) {
        this.projectService = projectService;
        this.userRepository = userRepository;
    }

    @GetMapping("/check-code")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Check project code uniqueness", description = "Returns whether a project code is already taken. Available to all authenticated users.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Uniqueness result")
    })
    public ResponseEntity<Boolean> checkCode(@RequestParam String code) {
        return ResponseEntity.ok(!projectService.existsByCode(code.trim()));
    }

    @PostMapping
    @PreAuthorize("hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Create a project", description = "Creates a project with unique code. PMO or Admin only.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Project created successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "403", description = "Forbidden — not a PMO or Admin"),
        @ApiResponse(responseCode = "409", description = "Project code already exists")
    })
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        ProjectResponse response = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List projects", description = "Returns projects based on user role. PMO/Admin: all projects. PM: own projects. Team Member: member projects.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of projects"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<ProjectResponse>> getProjects(
            @AuthenticationPrincipal UserDetails userDetails) {
        var user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", userDetails.getUsername()));
        List<ProjectResponse> projects = projectService.getUserProjects(user.getId(), user.getRole());
        return ResponseEntity.ok(projects);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Update project", description = "Updates project name, code, or description. PMO or Admin only.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Project updated"),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "403", description = "Forbidden — not a PMO or Admin"),
        @ApiResponse(responseCode = "404", description = "Project not found"),
        @ApiResponse(responseCode = "409", description = "Project code already exists")
    })
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }

    @PutMapping("/{id}/assign-pm")
    @PreAuthorize("hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Assign project PM", description = "Assigns a PM or PMO user as the project manager. PMO or Admin only.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "PM assigned successfully"),
        @ApiResponse(responseCode = "400", description = "User does not have PM or PMO role"),
        @ApiResponse(responseCode = "403", description = "Forbidden — not a PMO or Admin"),
        @ApiResponse(responseCode = "404", description = "Project or user not found")
    })
    public ResponseEntity<ProjectResponse> assignPm(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody AssignPmRequest request) {
        return ResponseEntity.ok(projectService.assignPm(id, request.getPmUserId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PMO') or hasRole('ADMIN')")
    @Operation(summary = "Deactivate project", description = "Soft-deactivates a project (status=inactive). PMO or Admin only.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Project deactivated"),
        @ApiResponse(responseCode = "403", description = "Forbidden — not a PMO or Admin"),
        @ApiResponse(responseCode = "404", description = "Project not found"),
        @ApiResponse(responseCode = "409", description = "Project is already inactive")
    })
    public ResponseEntity<Void> deactivateProject(@PathVariable @Min(1) Long id) {
        projectService.deactivateProject(id);
        return ResponseEntity.noContent().build();
    }
}
