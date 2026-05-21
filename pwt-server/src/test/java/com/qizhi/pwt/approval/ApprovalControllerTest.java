package com.qizhi.pwt.approval;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.qizhi.pwt.approval.dto.OverrideRequest;
import com.qizhi.pwt.approval.dto.PendingEntryGroup;
import com.qizhi.pwt.approval.dto.PendingEntryResponse;
import com.qizhi.pwt.approval.dto.ProjectSummaryResponse;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.GlobalExceptionHandler;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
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
class ApprovalControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Mock
    private ApprovalService approvalService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ApprovalController approvalController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(approvalController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void setSecurityContext(String username, String role) {
        UserDetails principal = new org.springframework.security.core.userdetails.User(
                username, "", List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        var auth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private User sampleUser() {
        User user = new User("pmuser", "pm@test.com", "hash", "PM User", com.qizhi.pwt.common.Role.PM);
        user.setId(2L);
        user.setActive(true);
        return user;
    }

    // --- getSummary ---

    @Test
    void getSummary_shouldReturnSummaryList() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(sampleUser()));

        ProjectSummaryResponse summary = new ProjectSummaryResponse(
                1L, "Project A", "PA", 480, 1, 0, 0, List.of(), null);
        when(approvalService.getSummary(2L, "daily")).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/v1/projects/managed/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(1))
                .andExpect(jsonPath("$[0].projectName").value("Project A"))
                .andExpect(jsonPath("$[0].totalMinutes").value(480));
    }

    @Test
    void getSummary_withWeeklyPeriod_shouldPassPeriod() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(sampleUser()));
        when(approvalService.getSummary(2L, "weekly")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/projects/managed/summary")
                        .param("period", "weekly"))
                .andExpect(status().isOk());
    }

    // --- getPendingEntries ---

    @Test
    void getPendingEntries_shouldReturnGroupedList() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(sampleUser()));

        PendingEntryResponse resp = new PendingEntryResponse(
                1L, 1L, "Project A", LocalDate.now(), 480, "note", "PENDING", Instant.now(), LocalDate.now());
        PendingEntryGroup group = new PendingEntryGroup(1L, "Team Member", List.of(resp));
        when(approvalService.getPendingEntries(2L)).thenReturn(List.of(group));

        mockMvc.perform(get("/api/v1/projects/managed/entries/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(1))
                .andExpect(jsonPath("$[0].userDisplayName").value("Team Member"))
                .andExpect(jsonPath("$[0].entries[0].id").value(1));
    }

    // --- approve ---

    @Test
    void approve_shouldReturnApprovedEntry() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(sampleUser()));

        PendingEntryResponse resp = new PendingEntryResponse(
                1L, 1L, "Project A", LocalDate.now(), 480, "note", "APPROVED", Instant.now(), LocalDate.now());
        when(approvalService.approveEntry(1L, 2L)).thenReturn(resp);

        mockMvc.perform(post("/api/v1/time-entries/1/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void approve_conflict_shouldReturn409() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(sampleUser()));
        when(approvalService.approveEntry(1L, 2L)).thenThrow(new ConflictException("Entry is already approved"));

        mockMvc.perform(post("/api/v1/time-entries/1/approve"))
                .andExpect(status().isConflict());
    }

    // --- reject ---

    @Test
    void reject_shouldReturnRejectedEntry() throws Exception {
        setSecurityContext("pmuser", "PM");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(sampleUser()));

        PendingEntryResponse resp = new PendingEntryResponse(
                1L, 1L, "Project A", LocalDate.now(), 480, "bad entry", "REJECTED", Instant.now(), LocalDate.now());
        when(approvalService.rejectEntry(1L, 2L, "bad entry")).thenReturn(resp);

        mockMvc.perform(post("/api/v1/time-entries/1/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"bad entry\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    // --- override ---

    @Test
    void overrideEntry_shouldReturnOverriddenEntry() throws Exception {
        setSecurityContext("pmuser", "PMO");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(sampleUser()));

        PendingEntryResponse resp = new PendingEntryResponse(
                1L, 1L, "Project A", LocalDate.now(), 240, "corrected", "APPROVED", Instant.now(), LocalDate.now());
        when(approvalService.overrideEntry(eq(1L), eq(2L), any(OverrideRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/time-entries/1/override")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correctedDurationMinutes\":240,\"correctedNote\":\"corrected\",\"auditNote\":\"PMO fix\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durationMinutes").value(240));
    }

    @Test
    void overrideEntry_conflict_shouldReturn409() throws Exception {
        setSecurityContext("pmuser", "PMO");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(sampleUser()));
        when(approvalService.overrideEntry(eq(1L), eq(2L), any(OverrideRequest.class)))
                .thenThrow(new ConflictException("Only approved entries can be overridden"));

        mockMvc.perform(post("/api/v1/time-entries/1/override")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correctedDurationMinutes\":240,\"correctedNote\":\"\",\"auditNote\":\"fix\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void reject_withoutComment_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/time-entries/1/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
