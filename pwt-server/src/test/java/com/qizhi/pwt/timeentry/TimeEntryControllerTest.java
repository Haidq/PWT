package com.qizhi.pwt.timeentry;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.GlobalExceptionHandler;
import com.qizhi.pwt.timeentry.dto.TimeEntryRequest;
import com.qizhi.pwt.timeentry.dto.TimeEntryResponse;
import com.qizhi.pwt.timeentry.dto.TimeEntryUpdateRequest;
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

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TimeEntryControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Mock
    private TimeEntryService timeEntryService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TimeEntryController timeEntryController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(timeEntryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private User sampleTeamMember() {
        User user = new User("tmmember", "tm@test.com", "hash", "Team Member", Role.TEAM_MEMBER);
        user.setId(2L);
        return user;
    }

    private TimeEntryResponse sampleEntryResponse() {
        return new TimeEntryResponse(
                1L, 1L, "Project Alpha", LocalDate.of(2026, 5, 18),
                480, "Worked on API integration", "PENDING",
                Instant.now(), LocalDate.of(2026, 5, 18), Instant.now()
        );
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
    void createTimeEntry_shouldReturn201() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));
        when(timeEntryService.create(any(TimeEntryRequest.class), eq(2L))).thenReturn(sampleEntryResponse());

        TimeEntryRequest request = new TimeEntryRequest(1L, LocalDate.of(2026, 5, 18), 480, "Worked on API integration");

        mockMvc.perform(post("/api/v1/time-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectName").value("Project Alpha"))
                .andExpect(jsonPath("$.durationMinutes").value(480));
    }

    @Test
    void createTimeEntry_withZeroDuration_shouldReturn400() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");

        TimeEntryRequest request = new TimeEntryRequest(1L, LocalDate.of(2026, 5, 18), 0, "Test");

        mockMvc.perform(post("/api/v1/time-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTimeEntry_unassignedProject_shouldReturn403() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));
        when(timeEntryService.create(any(TimeEntryRequest.class), eq(2L)))
                .thenThrow(new org.springframework.security.access.AccessDeniedException("User is not assigned to this project"));

        TimeEntryRequest request = new TimeEntryRequest(999L, LocalDate.of(2026, 5, 18), 480, null);

        mockMvc.perform(post("/api/v1/time-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getEntries_shouldReturn200() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));
        when(timeEntryService.getEntriesByDate(eq(LocalDate.of(2026, 5, 18)), eq(2L), isNull()))
                .thenReturn(List.of(sampleEntryResponse()));

        mockMvc.perform(get("/api/v1/time-entries")
                        .param("entryDate", "2026-05-18"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getEntries_empty_shouldReturn200WithEmptyList() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));
        when(timeEntryService.getEntriesByDate(eq(LocalDate.of(2026, 5, 18)), eq(2L), isNull()))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/time-entries")
                        .param("entryDate", "2026-05-18"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Note: unauthenticated access (401) is enforced by Spring Security filter chain,
    // not by controller-level @PreAuthorize. Standalone MockMvc does not test the filter chain.
    // Integration tests cover this case.

    @Test
    void updateTimeEntry_shouldReturn200() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));
        when(timeEntryService.update(eq(1L), any(TimeEntryUpdateRequest.class), eq(2L)))
                .thenReturn(sampleEntryResponse());

        TimeEntryUpdateRequest request = new TimeEntryUpdateRequest(240, "Updated note");

        mockMvc.perform(put("/api/v1/time-entries/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectName").value("Project Alpha"))
                .andExpect(jsonPath("$.durationMinutes").value(480));
    }

    @Test
    void updateTimeEntry_conflict_shouldReturn409() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));
        when(timeEntryService.update(eq(1L), any(TimeEntryUpdateRequest.class), eq(2L)))
                .thenThrow(new ConflictException("Cannot modify an approved entry"));

        TimeEntryUpdateRequest request = new TimeEntryUpdateRequest(240, "Updated note");

        mockMvc.perform(put("/api/v1/time-entries/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void getEntries_withStatusFilter_shouldReturn200() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));
        when(timeEntryService.getEntriesByDate(LocalDate.of(2026, 5, 18), 2L, "PENDING"))
                .thenReturn(List.of(sampleEntryResponse()));

        mockMvc.perform(get("/api/v1/time-entries")
                        .param("entryDate", "2026-05-18")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getMyEntries_shouldReturnRejectedList() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));

        TimeEntryResponse resp = new TimeEntryResponse(
                1L, 1L, "Project A", LocalDate.now(), 480, "bad", "REJECTED",
                Instant.now(), LocalDate.now(), Instant.now(), "Insufficient details", "PM User");
        when(timeEntryService.getEntriesByStatus(2L, "REJECTED")).thenReturn(List.of(resp));

        mockMvc.perform(get("/api/v1/me/entries")
                        .param("status", "REJECTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("REJECTED"))
                .andExpect(jsonPath("$[0].rejectionReason").value("Insufficient details"))
                .andExpect(jsonPath("$[0].rejectedByPmName").value("PM User"));
    }

    @Test
    void resubmit_shouldReturn200() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));

        TimeEntryResponse resp = new TimeEntryResponse(
                1L, 1L, "Project A", LocalDate.now(), 480, "fixed", "PENDING",
                Instant.now(), LocalDate.now(), Instant.now());
        when(timeEntryService.resubmit(1L, 2L)).thenReturn(resp);

        mockMvc.perform(post("/api/v1/time-entries/1/resubmit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void resubmit_conflict_shouldReturn409() throws Exception {
        setSecurityContext("tmmember", "TEAM_MEMBER");
        when(userRepository.findByUsername("tmmember")).thenReturn(Optional.of(sampleTeamMember()));
        when(timeEntryService.resubmit(1L, 2L)).thenThrow(new ConflictException("Only rejected entries can be resubmitted"));

        mockMvc.perform(post("/api/v1/time-entries/1/resubmit"))
                .andExpect(status().isConflict());
    }
}
