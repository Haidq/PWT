package com.qizhi.pwt.projectmember;

import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.project.dto.ProjectResponse;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.projectmember.dto.ManagedProjectResponse;
import com.qizhi.pwt.projectmember.dto.ProjectMemberResponse;
import com.qizhi.pwt.projectmember.dto.UserProjectResponse;
import com.qizhi.pwt.projectmember.model.ProjectMember;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectMemberService(ProjectMemberRepository projectMemberRepository,
                                 ProjectRepository projectRepository,
                                 UserRepository userRepository) {
        this.projectMemberRepository = projectMemberRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ProjectMemberResponse addMember(Long projectId, Long userId, Long currentUserId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (!isUserProjectPm(project, currentUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to manage members for this project");
        }

        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new ConflictException("User is already a member of this project");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalArgumentException("Cannot add deactivated user to a project");
        }

        ProjectMember member = new ProjectMember(project, user, "TEAM_MEMBER");
        try {
            member = projectMemberRepository.save(member);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("User is already a member of this project");
        }
        return toMemberResponse(member);
    }

    @Transactional
    public Optional<ProjectResponse> removeMember(Long projectId, Long userId, Long currentUserId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        if (!isUserProjectPm(project, currentUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to manage members for this project");
        }

        ProjectMember member = projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("ProjectMember not found for project " + projectId + " and user " + userId));

        String role = member.getRoleInProject();
        projectMemberRepository.delete(member);

        if ("PM".equals(role)) {
            long remainingPms = projectMemberRepository.countByProjectIdAndRoleInProject(projectId, "PM");
            if (remainingPms == 0) {
                User newPm = userRepository.findById(currentUserId)
                        .orElseThrow(() -> new ResourceNotFoundException("User", currentUserId));
                project.setPmUser(newPm);
                ProjectResponse response = new ProjectResponse(
                        project.getId(), project.getName(), project.getCode(), project.getDescription(),
                        newPm.getId(), newPm.getDisplayName(), project.getStatus(), project.getCreatedAt()
                );
                response.setMessage("Last PM removed. Project PM reassigned to " + newPm.getDisplayName() + ".");
                return Optional.of(response);
            }
        }

        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public List<ManagedProjectResponse> getManagedProjects(Long currentUserId) {
        List<Project> projects = projectRepository.findByPmUserIdAndStatus(currentUserId, "active");

        List<Long> additionalProjectIds = projectMemberRepository.findByUserId(currentUserId)
                .stream()
                .filter(pm -> "PM".equals(pm.getRoleInProject()))
                .map(pm -> pm.getProject().getId())
                .collect(Collectors.toList());

        if (!additionalProjectIds.isEmpty()) {
            List<Project> additionalProjects = projectRepository.findAllById(additionalProjectIds)
                    .stream()
                    .filter(p -> "active".equals(p.getStatus()))
                    .filter(p -> p.getPmUser() == null || !p.getPmUser().getId().equals(currentUserId))
                    .collect(Collectors.toList());
            projects.addAll(additionalProjects);
        }

        return projects.stream()
                .map(this::toManagedResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProjectResponse> getMyProjects(Long currentUserId) {
        List<ProjectMember> memberships = projectMemberRepository.findByUserId(currentUserId);

        return memberships.stream()
                .map(m -> {
                    Project p = m.getProject();
                    if (p == null || !"active".equals(p.getStatus())) {
                        return null;
                    }
                    return new UserProjectResponse(p.getId(), p.getName(), p.getCode(),
                            p.getStatus(), m.getCreatedAt());
                })
                .filter(r -> r != null)
                .collect(Collectors.toList());
    }

    private boolean isUserProjectPm(Project project, Long userId) {
        if (project.getPmUser() != null && project.getPmUser().getId().equals(userId)) {
            return true;
        }
        return projectMemberRepository.findByProjectIdAndUserId(project.getId(), userId)
                .map(m -> "PM".equals(m.getRoleInProject()))
                .orElse(false);
    }

    private ProjectMemberResponse toMemberResponse(ProjectMember member) {
        return new ProjectMemberResponse(
                member.getId(),
                member.getProject().getId(),
                member.getUser().getId(),
                member.getUser().getDisplayName(),
                member.getRoleInProject(),
                member.getCreatedAt()
        );
    }

    private ManagedProjectResponse toManagedResponse(Project project) {
        List<ProjectMemberResponse> members = projectMemberRepository.findByProjectId(project.getId())
                .stream()
                .map(this::toMemberResponse)
                .collect(Collectors.toList());

        return new ManagedProjectResponse(
                project.getId(),
                project.getName(),
                project.getCode(),
                project.getStatus(),
                members
        );
    }
}
