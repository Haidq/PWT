package com.qizhi.pwt.projectmember;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.projectmember.dto.ManagedProjectResponse;
import com.qizhi.pwt.projectmember.dto.ProjectMemberResponse;
import com.qizhi.pwt.projectmember.dto.UserProjectResponse;
import com.qizhi.pwt.projectmember.model.ProjectMember;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.qizhi.pwt.project.dto.ProjectResponse;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectMemberServiceTest {

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    private ProjectMemberService projectMemberService;

    @BeforeEach
    void setUp() {
        projectMemberService = new ProjectMemberService(projectMemberRepository, projectRepository, userRepository);
    }

    private Project sampleProject() {
        Project p = new Project("Test Project", "T-001", null);
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(2L);
        p.setPmUser(pmUser);
        return p;
    }

    private User sampleTeamMember() {
        User u = new User("member", "m@test.com", "hash", "Team Member", Role.TEAM_MEMBER);
        u.setId(3L);
        u.setActive(true);
        return u;
    }

    @Test
    void addMember_shouldSucceed() {
        Project project = sampleProject();
        User user = sampleTeamMember();

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(projectMemberRepository.existsByProjectIdAndUserId(1L, 3L)).thenReturn(false);
        when(projectMemberRepository.save(any(ProjectMember.class))).thenAnswer(inv -> {
            ProjectMember pm = inv.getArgument(0);
            return pm;
        });

        ProjectMemberResponse response = projectMemberService.addMember(1L, 3L, 2L);

        assertNotNull(response);
        assertEquals("Team Member", response.getUserName());
        assertEquals("TEAM_MEMBER", response.getRoleInProject());
    }

    @Test
    void addMember_shouldThrowWhenProjectNotFound() {
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> projectMemberService.addMember(999L, 3L, 2L));
    }

    @Test
    void addMember_shouldThrowWhenUserNotFound() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject()));
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> projectMemberService.addMember(1L, 999L, 2L));
    }

    @Test
    void addMember_shouldThrowWhenDuplicate() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject()));
        when(userRepository.findById(3L)).thenReturn(Optional.of(sampleTeamMember()));
        when(projectMemberRepository.existsByProjectIdAndUserId(1L, 3L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> projectMemberService.addMember(1L, 3L, 2L));
    }

    @Test
    void addMember_shouldThrowWhenNotProjectPm() {
        Project project = sampleProject();
        project.setPmUser(null); // no PM set, must check project_members
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(3L)).thenReturn(Optional.of(sampleTeamMember()));
        lenient().when(projectMemberRepository.findByProjectIdAndUserId(1L, 2L)).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class,
                () -> projectMemberService.addMember(1L, 3L, 2L));
    }

    @Test
    void addMember_shouldThrowWhenUserDeactivated() {
        Project project = sampleProject();
        User deactivatedUser = sampleTeamMember();
        deactivatedUser.setActive(false);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(3L)).thenReturn(Optional.of(deactivatedUser));

        assertThrows(IllegalArgumentException.class,
                () -> projectMemberService.addMember(1L, 3L, 2L));
    }

    @Test
    void removeMember_shouldSucceed() {
        Project project = sampleProject();
        User member = sampleTeamMember();
        ProjectMember pm = new ProjectMember(project, member, "TEAM_MEMBER");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.findByProjectIdAndUserId(1L, 3L)).thenReturn(Optional.of(pm));

        Optional<ProjectResponse> result = projectMemberService.removeMember(1L, 3L, 2L);

        assertTrue(result.isEmpty());
        verify(projectMemberRepository).delete(pm);
    }

    @Test
    void removeMember_shouldReassignWhenLastPm() {
        Project project = sampleProject();
        User member = new User("pmember", "pm2@test.com", "hash", "PM Member", Role.PM);
        member.setId(3L);
        ProjectMember pm = new ProjectMember(project, member, "PM");

        User currentUser = new User("current", "c@test.com", "hash", "Current User", Role.PMO);
        currentUser.setId(2L);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.findByProjectIdAndUserId(1L, 3L)).thenReturn(Optional.of(pm));
        when(projectMemberRepository.countByProjectIdAndRoleInProject(1L, "PM")).thenReturn(0L);
        when(userRepository.findById(2L)).thenReturn(Optional.of(currentUser));

        Optional<ProjectResponse> result = projectMemberService.removeMember(1L, 3L, 2L);

        assertTrue(result.isPresent());
        ProjectResponse response = result.get();
        assertEquals("Current User", response.getPmName());
        assertNotNull(response.getMessage());
        assertTrue(response.getMessage().contains("reassigned"));
        verify(projectMemberRepository).delete(pm);
        assertEquals(currentUser, project.getPmUser());
    }

    @Test
    void removeMember_shouldNotReassignWhenMultiplePms() {
        Project project = sampleProject();
        User member = new User("pmember", "pm2@test.com", "hash", "PM Member", Role.PM);
        member.setId(3L);
        ProjectMember pm = new ProjectMember(project, member, "PM");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.findByProjectIdAndUserId(1L, 3L)).thenReturn(Optional.of(pm));
        when(projectMemberRepository.countByProjectIdAndRoleInProject(1L, "PM")).thenReturn(2L);

        Optional<ProjectResponse> result = projectMemberService.removeMember(1L, 3L, 2L);

        assertTrue(result.isEmpty());
        verify(projectMemberRepository).delete(pm);
    }

    @Test
    void getMyProjects_shouldReturnActiveOnly() {
        User user = sampleTeamMember();
        Project activeProject = sampleProject();
        Project inactiveProject = new Project("Inactive", "I-001", null);
        inactiveProject.setStatus("inactive");

        ProjectMember activeMembership = new ProjectMember(activeProject, user, "TEAM_MEMBER");
        ProjectMember inactiveMembership = new ProjectMember(inactiveProject, user, "TEAM_MEMBER");

        when(projectMemberRepository.findByUserId(3L)).thenReturn(List.of(activeMembership, inactiveMembership));

        List<UserProjectResponse> result = projectMemberService.getMyProjects(3L);

        assertEquals(1, result.size());
        assertEquals("Test Project", result.get(0).getName());
    }

    @Test
    void getMyProjects_shouldReturnEmptyWhenNoAssignments() {
        when(projectMemberRepository.findByUserId(3L)).thenReturn(List.of());

        List<UserProjectResponse> result = projectMemberService.getMyProjects(3L);

        assertTrue(result.isEmpty());
    }
}
