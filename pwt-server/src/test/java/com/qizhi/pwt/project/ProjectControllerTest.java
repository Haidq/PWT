package com.qizhi.pwt.project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.GlobalExceptionHandler;
import com.qizhi.pwt.project.dto.AssignPmRequest;
import com.qizhi.pwt.project.dto.ProjectRequest;
import com.qizhi.pwt.project.dto.ProjectResponse;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ProjectService projectService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectController projectController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(projectController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private User samplePmoUser() {
        User user = new User("pmoadmin", "pmo@test.com", "hash", "PMO Admin", Role.PMO);
        user.setId(1L);
        return user;
    }

    private User samplePmUser() {
        User user = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        user.setId(2L);
        return user;
    }

    private User sampleAdminUser() {
        User user = new User("admin", "admin@test.com", "hash", "Admin User", Role.ADMIN);
        user.setId(3L);
        return user;
    }

    private ProjectResponse sampleProject() {
        return new ProjectResponse(1L, "Test Project", "TEST-001", "Description",
                1L, "PMO Admin", "active", Instant.now());
    }

    private ProjectResponse sampleProjectWithPm() {
        return new ProjectResponse(2L, "PM Project", "PM-PROJ", "PM project",
                2L, "PM User", "active", Instant.now());
    }

    private void setSecurityContext(String username, String role) {
        UserDetails principal = new org.springframework.security.core.userdetails.User(
                username, "", List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        org.springframework.security.authentication.UsernamePasswordAuthenticationToken auth =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void createProject_shouldReturn201() throws Exception {
        ProjectRequest request = new ProjectRequest("New Project", "NEW-001", "Description");
        when(projectService.createProject(any(ProjectRequest.class))).thenReturn(sampleProject());

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Project"));
    }

    @Test
    void createProject_withDuplicateCode_shouldReturn409() throws Exception {
        ProjectRequest request = new ProjectRequest("New Project", "EXISTING", "Description");
        when(projectService.createProject(any(ProjectRequest.class)))
                .thenThrow(new com.qizhi.pwt.common.exception.ConflictException("Project code already exists"));

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllProjects_asPMO_shouldReturn200() throws Exception {
        setSecurityContext("pmoadmin", "PMO");
        when(userRepository.findByUsername("pmoadmin")).thenReturn(Optional.of(samplePmoUser()));
        when(projectService.getUserProjects(eq(1L), eq(Role.PMO))).thenReturn(List.of(sampleProject(), sampleProjectWithPm()));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getProjects_asPM_shouldReturnOnlyOwnProjects() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(samplePmUser()));
        when(projectService.getUserProjects(eq(2L), eq(Role.PM))).thenReturn(List.of(sampleProjectWithPm()));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void assignPm_shouldReturn200() throws Exception {
        AssignPmRequest request = new AssignPmRequest(2L);
        when(projectService.assignPm(eq(1L), eq(2L))).thenReturn(sampleProjectWithPm());

        mockMvc.perform(put("/api/v1/projects/1/assign-pm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pmName").value("PM User"));
    }

    @Test
    void assignPm_withNonPmUser_shouldReturn400() throws Exception {
        AssignPmRequest request = new AssignPmRequest(99L);
        when(projectService.assignPm(eq(1L), eq(99L)))
                .thenThrow(new IllegalArgumentException("User must have PM or PMO role to be assigned as project PM"));

        mockMvc.perform(put("/api/v1/projects/1/assign-pm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deactivateProject_shouldReturn204() throws Exception {
        doNothing().when(projectService).deactivateProject(1L);

        mockMvc.perform(delete("/api/v1/projects/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void createProject_asAdmin_shouldReturn201() throws Exception {
        ProjectRequest request = new ProjectRequest("Admin Project", "ADM-001", "Created by admin");
        when(projectService.createProject(any(ProjectRequest.class))).thenReturn(sampleProject());

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void getProjects_asAdmin_shouldReturn200() throws Exception {
        setSecurityContext("admin", "ADMIN");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(sampleAdminUser()));
        when(projectService.getUserProjects(eq(3L), eq(Role.ADMIN))).thenReturn(List.of(sampleProject(), sampleProjectWithPm()));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void deactivateProject_asAdmin_shouldReturn204() throws Exception {
        doNothing().when(projectService).deactivateProject(1L);

        mockMvc.perform(delete("/api/v1/projects/1"))
                .andExpect(status().isNoContent());
    }
}
