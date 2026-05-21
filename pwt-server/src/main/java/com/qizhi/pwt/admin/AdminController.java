package com.qizhi.pwt.admin;

import com.qizhi.pwt.admin.dto.AdminSummaryResponse;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.project.dto.ProjectResponse;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.timeentry.dto.TimeEntryResponse;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.dto.UserResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/admin", produces = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public AdminController(AdminService adminService, ProjectRepository projectRepository,
                           UserRepository userRepository) {
        this.adminService = adminService;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/projects")
    public List<ProjectResponse> getProjects() {
        return projectRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toProjectResponse)
                .toList();
    }

    @GetMapping("/entries")
    public List<TimeEntryResponse> getEntries(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return adminService.getEntries(projectId, userId, dateFrom, dateTo);
    }

    @GetMapping("/users")
    public List<UserResponse> getUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(user -> new UserResponse(
                        user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName(),
                        user.getRole().name(), user.getDepartment(), user.getActive(), user.getCreatedAt()))
                .toList();
    }

    @GetMapping("/summary")
    public AdminSummaryResponse getSummary() {
        return adminService.getSummary();
    }

    private ProjectResponse toProjectResponse(Project project) {
        ProjectResponse resp = new ProjectResponse(
                project.getId(), project.getName(), project.getCode(), project.getDescription(),
                project.getPmUser() != null ? project.getPmUser().getId() : null,
                project.getPmUser() != null ? project.getPmUser().getDisplayName() : null,
                project.getStatus(), project.getCreatedAt());
        resp.setMemberCount(project.getMembers().size());
        return resp;
    }
}
