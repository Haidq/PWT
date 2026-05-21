package com.qizhi.pwt.project;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.dto.ProjectRequest;
import com.qizhi.pwt.project.dto.ProjectResponse;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(projectRepository, userRepository);
    }

    @Test
    void createProject_shouldThrowOnDuplicateCode() {
        ProjectRequest request = new ProjectRequest("Project", "DUP-001", null);
        when(projectRepository.existsByCode("DUP-001")).thenReturn(true);

        assertThrows(ConflictException.class, () -> projectService.createProject(request));
        verify(projectRepository, never()).save(any());
    }

    @Test
    void createProject_shouldSucceedWithUniqueCode() {
        ProjectRequest request = new ProjectRequest("Project", "NEW-001", "desc");
        when(projectRepository.existsByCode("NEW-001")).thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> {
            Project p = invocation.getArgument(0);
            return p;
        });

        ProjectResponse response = projectService.createProject(request);

        assertNotNull(response);
        assertEquals("Project", response.getName());
        assertEquals("NEW-001", response.getCode());
        assertEquals("active", response.getStatus());
    }

    @Test
    void assignPm_shouldThrowWhenUserNotPMorPMO() {
        Project project = new Project("Project", "P-001", null);
        User teamMember = new User("user", "user@test.com", "hash", "User", Role.TEAM_MEMBER);
        teamMember.setId(99L);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(99L)).thenReturn(Optional.of(teamMember));

        assertThrows(IllegalArgumentException.class, () -> projectService.assignPm(1L, 99L));
    }

    @Test
    void assignPm_shouldSucceedWhenUserIsPM() {
        Project project = new Project("Project", "P-001", null);
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(5L);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(5L)).thenReturn(Optional.of(pmUser));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse response = projectService.assignPm(1L, 5L);

        assertEquals(5L, response.getPmUserId().longValue());
        assertEquals("PM User", response.getPmName());
    }

    @Test
    void assignPm_shouldSucceedWhenUserIsPMO() {
        Project project = new Project("Project", "P-001", null);
        User pmoUser = new User("pmouser", "pmo@test.com", "hash", "PMO User", Role.PMO);
        pmoUser.setId(5L);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(5L)).thenReturn(Optional.of(pmoUser));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse response = projectService.assignPm(1L, 5L);

        assertEquals(5L, response.getPmUserId().longValue());
        assertEquals("PMO User", response.getPmName());
    }

    @Test
    void assignPm_shouldThrowWhenProjectNotFound() {
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.assignPm(999L, 1L));
    }

    @Test
    void getUserProjects_asPMO_shouldReturnAll() {
        Project p1 = new Project("P1", "P1", null);
        Project p2 = new Project("P2", "P2", null);
        when(projectRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(p1, p2));

        List<ProjectResponse> result = projectService.getUserProjects(1L, Role.PMO);

        assertEquals(2, result.size());
    }

    @Test
    void getUserProjects_asAdmin_shouldReturnAll() {
        Project p1 = new Project("P1", "P1", null);
        when(projectRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(p1));

        List<ProjectResponse> result = projectService.getUserProjects(1L, Role.ADMIN);

        assertEquals(1, result.size());
    }

    @Test
    void getUserProjects_asPM_shouldReturnOwn() {
        Project p = new Project("P1", "P1", null);
        when(projectRepository.findByPmUserIdAndStatus(2L, "active")).thenReturn(List.of(p));

        List<ProjectResponse> result = projectService.getUserProjects(2L, Role.PM);

        assertEquals(1, result.size());
    }

    @Test
    void getUserProjects_asTeamMember_shouldReturnMemberProjects() {
        Project p = new Project("P1", "P1", null);
        when(projectRepository.findByMembers_Id(3L)).thenReturn(List.of(p));

        List<ProjectResponse> result = projectService.getUserProjects(3L, Role.TEAM_MEMBER);

        assertEquals(1, result.size());
    }

    @Test
    void reassignProjectsOnUserDeactivation_shouldReassignActiveProjects() {
        Project p1 = new Project("P1", "P1", null);
        Project p2 = new Project("P2", "P2", null);
        User newPm = new User("newpm", "new@test.com", "hash", "New PM", Role.PMO);
        newPm.setId(10L);

        when(projectRepository.findByPmUserIdAndStatus(5L, "active")).thenReturn(List.of(p1, p2));
        when(userRepository.findById(10L)).thenReturn(Optional.of(newPm));

        projectService.reassignProjectsOnUserDeactivation(5L, 10L);

        verify(projectRepository, never()).save(any(Project.class));
        assertEquals(newPm, p1.getPmUser());
        assertEquals(newPm, p2.getPmUser());
    }

    @Test
    void reassignProjectsOnUserDeactivation_withNullPm_shouldClearAssignment() {
        Project p1 = new Project("P1", "P1", null);
        when(projectRepository.findByPmUserIdAndStatus(5L, "active")).thenReturn(List.of(p1));

        projectService.reassignProjectsOnUserDeactivation(5L, null);

        verify(projectRepository, never()).save(any(Project.class));
        assertNull(p1.getPmUser());
    }

    @Test
    void reassignProjectsOnUserDeactivation_withNoActiveProjects_shouldDoNothing() {
        when(projectRepository.findByPmUserIdAndStatus(5L, "active")).thenReturn(List.of());

        projectService.reassignProjectsOnUserDeactivation(5L, 10L);

        verify(projectRepository, never()).save(any());
    }

    @Test
    void deactivateProject_shouldSetStatusInactive() {
        Project project = new Project("P1", "P1", null);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        projectService.deactivateProject(1L);

        assertEquals("inactive", project.getStatus());
    }

    @Test
    void deactivateProject_shouldThrowWhenAlreadyInactive() {
        Project project = new Project("P1", "P1", null);
        project.setStatus("inactive");
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(ConflictException.class, () -> projectService.deactivateProject(1L));
    }

    @Test
    void updateProject_shouldThrowOnDuplicateCode() {
        Project project = new Project("P1", "OLD-CODE", null);
        ProjectRequest request = new ProjectRequest("P1", "NEW-CODE", null);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.existsByCode("NEW-CODE")).thenReturn(true);

        assertThrows(ConflictException.class, () -> projectService.updateProject(1L, request));
    }

    @Test
    void updateProject_shouldSucceedWithUniqueCode() {
        Project project = new Project("P1", "CODE", null);
        ProjectRequest request = new ProjectRequest("Updated", "CODE", "new desc");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse response = projectService.updateProject(1L, request);

        assertEquals("Updated", response.getName());
        assertEquals("CODE", response.getCode());
    }
}
