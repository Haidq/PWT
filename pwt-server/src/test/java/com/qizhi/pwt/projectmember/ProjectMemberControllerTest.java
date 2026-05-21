package com.qizhi.pwt.projectmember;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.GlobalExceptionHandler;
import com.qizhi.pwt.projectmember.dto.AddMemberRequest;
import com.qizhi.pwt.projectmember.dto.ManagedProjectResponse;
import com.qizhi.pwt.projectmember.dto.ProjectMemberResponse;
import com.qizhi.pwt.projectmember.dto.UserProjectResponse;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProjectMemberControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ProjectMemberService projectMemberService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectMemberController projectMemberController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(projectMemberController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private User samplePmUser() {
        User user = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        user.setId(2L);
        return user;
    }

    private ProjectMemberResponse sampleMemberResponse() {
        return new ProjectMemberResponse(1L, 1L, 3L, "Zhang Wei", "TEAM_MEMBER", Instant.now());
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
    void addMember_shouldReturn200() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(samplePmUser()));
        when(projectMemberService.addMember(eq(1L), eq(3L), eq(2L))).thenReturn(sampleMemberResponse());

        AddMemberRequest request = new AddMemberRequest(3L);

        mockMvc.perform(post("/api/v1/projects/1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("Zhang Wei"));
    }

    @Test
    void addMember_duplicate_shouldReturn400() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(samplePmUser()));
        when(projectMemberService.addMember(eq(1L), eq(3L), eq(2L)))
                .thenThrow(new com.qizhi.pwt.common.exception.ConflictException("User is already a member of this project"));

        AddMemberRequest request = new AddMemberRequest(3L);

        mockMvc.perform(post("/api/v1/projects/1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void addMember_asNonPm_shouldReturn403() throws Exception {
        setSecurityContext("user", "TEAM_MEMBER");
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(samplePmUser()));
        when(projectMemberService.addMember(eq(1L), eq(3L), eq(2L)))
                .thenThrow(new org.springframework.security.access.AccessDeniedException("Only the project PM can manage team members"));

        AddMemberRequest request = new AddMemberRequest(3L);

        mockMvc.perform(post("/api/v1/projects/1/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void removeMember_shouldReturn204() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(samplePmUser()));
        when(projectMemberService.removeMember(eq(1L), eq(3L), eq(2L))).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/v1/projects/1/members/3"))
                .andExpect(status().isNoContent());
    }

    @Test
    void removeLastPm_shouldReturn200() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(samplePmUser()));
        com.qizhi.pwt.project.dto.ProjectResponse reassignResponse =
                new com.qizhi.pwt.project.dto.ProjectResponse(1L, "Project", "P-001", null, 2L, "PM User", "active", Instant.now());
        when(projectMemberService.removeMember(eq(1L), eq(3L), eq(2L))).thenReturn(Optional.of(reassignResponse));

        mockMvc.perform(delete("/api/v1/projects/1/members/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pmName").value("PM User"));
    }

    @Test
    void getManagedProjects_shouldReturn200() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(samplePmUser()));
        ManagedProjectResponse managed = new ManagedProjectResponse(1L, "Project", "P-001", "active", List.of());
        when(projectMemberService.getManagedProjects(2L)).thenReturn(List.of(managed));

        mockMvc.perform(get("/api/v1/projects/managed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getMyProjects_shouldReturn200() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(samplePmUser()));
        UserProjectResponse myProject = new UserProjectResponse(1L, "Project", "P-001", "active", Instant.now());
        when(projectMemberService.getMyProjects(2L)).thenReturn(List.of(myProject));

        mockMvc.perform(get("/api/v1/me/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    // Note: @PreAuthorize 401 tests are covered by Spring Security integration.
    // Standalone MockMvc does not process @PreAuthorize annotations.
}
