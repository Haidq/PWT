package com.qizhi.pwt.project;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.dto.AssignPmRequest;
import com.qizhi.pwt.project.dto.ProjectRequest;
import com.qizhi.pwt.project.dto.ProjectResponse;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        return projectRepository.existsByCode(code);
    }

    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        String code = request.getCode().trim();
        if (projectRepository.existsByCode(code)) {
            throw new ConflictException("Project code already exists");
        }

        Project project = new Project(request.getName(), code, request.getDescription());
        project = projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getUserProjects(Long userId, Role userRole) {
        if (userRole == Role.PMO || userRole == Role.ADMIN) {
            return getAllProjects();
        } else if (userRole == Role.PM) {
            return projectRepository.findByPmUserIdAndStatus(userId, "active")
                    .stream()
                    .map(this::toResponse)
                    .collect(Collectors.toList());
        } else {
            // Team Member: projects where they are a member
            return projectRepository.findByMembers_Id(userId)
                    .stream()
                    .map(this::toResponse)
                    .collect(Collectors.toList());
        }
    }

    @Transactional
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));

        String newCode = request.getCode().trim();
        if (!project.getCode().equals(newCode)) {
            if (projectRepository.existsByCode(newCode)) {
                throw new ConflictException("Project code already exists");
            }
        }

        project.setName(request.getName());
        project.setCode(newCode);
        project.setDescription(request.getDescription());

        project = projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse assignPm(Long projectId, Long pmUserId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        User user = userRepository.findById(pmUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", pmUserId));

        if (user.getRole() != Role.PM && user.getRole() != Role.PMO) {
            throw new IllegalArgumentException("User must have PM or PMO role to be assigned as project PM");
        }

        project.setPmUser(user);
        project = projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional
    public void deactivateProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));

        if ("inactive".equals(project.getStatus())) {
            throw new ConflictException("Project is already inactive");
        }

        project.setStatus("inactive");
        projectRepository.save(project);
    }

    @Transactional
    public void reassignProjectsOnUserDeactivation(Long deactivatedUserId, Long newPmUserId) {
        List<Project> activeProjects = projectRepository.findByPmUserIdAndStatus(deactivatedUserId, "active");

        if (activeProjects.isEmpty()) {
            return;
        }

        User newPm = null;
        if (newPmUserId != null) {
            User user = userRepository.findById(newPmUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", newPmUserId));
            if (user.getRole() == Role.PM || user.getRole() == Role.PMO) {
                newPm = user;
            }
        }

        for (Project project : activeProjects) {
            project.setPmUser(newPm);
        }
    }

    private ProjectResponse toResponse(Project project) {
        String pmName = null;
        Long pmUserId = null;
        if (project.getPmUser() != null) {
            pmUserId = project.getPmUser().getId();
            pmName = project.getPmUser().getDisplayName();
        }

        ProjectResponse response = new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getCode(),
                project.getDescription(),
                pmUserId,
                pmName,
                project.getStatus(),
                project.getCreatedAt()
        );
        response.setMemberCount(project.getMembers().size());
        return response;
    }
}
