package com.qizhi.pwt.report;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.GlobalExceptionHandler;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReportService reportService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReportController reportController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(reportController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void setSecurityContext(String username, String role) {
        var principal = new org.springframework.security.core.userdetails.User(
                username, "", List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        var auth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private User sampleUser(String username, Role role) {
        User user = new User(username, username + "@test.com", "hash", username, role);
        user.setId(1L);
        user.setActive(true);
        return user;
    }

    @Test
    void export_pmo_shouldReturnCsv() throws Exception {
        setSecurityContext("pmo", "PMO");
        when(userRepository.findByUsername("pmo")).thenReturn(Optional.of(sampleUser("pmo", Role.PMO)));

        doNothing().when(reportService).exportCsv(any(), any(), any(), any(), any(), any());

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "csv")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string("Content-Disposition", "attachment; filename*=UTF-8''time-entries-2026-01-01-to-2026-01-31.csv"));
    }

    @Test
    void export_pmo_shouldReturnXlsx() throws Exception {
        setSecurityContext("pmo", "PMO");
        when(userRepository.findByUsername("pmo")).thenReturn(Optional.of(sampleUser("pmo", Role.PMO)));

        doNothing().when(reportService).exportXlsx(any(), any(), any(), any(), any(), any());

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "xlsx")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", "attachment; filename*=UTF-8''time-entries-2026-01-01-to-2026-01-31.xlsx"));
    }

    @Test
    void export_pm_shouldBeAllowed() throws Exception {
        setSecurityContext("pm", "PM");
        when(userRepository.findByUsername("pm")).thenReturn(Optional.of(sampleUser("pm", Role.PM)));

        doNothing().when(reportService).exportCsv(any(), any(), any(), any(), any(), any());

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "csv")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2026-01-31"))
                .andExpect(status().isOk());
    }

    @Test
    void export_dateFromAfterDateTo_shouldReturn400() throws Exception {
        setSecurityContext("pmo", "PMO");

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "csv")
                        .param("dateFrom", "2026-02-01")
                        .param("dateTo", "2026-01-31"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void export_rangeExceeds365Days_shouldReturn400() throws Exception {
        setSecurityContext("pmo", "PMO");

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "csv")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2027-01-31"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void export_invalidFormat_shouldReturn400() throws Exception {
        setSecurityContext("pmo", "PMO");

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "pdf")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2026-01-31"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void export_withProjectAndUserFilters_shouldPassParams() throws Exception {
        setSecurityContext("pmo", "PMO");
        when(userRepository.findByUsername("pmo")).thenReturn(Optional.of(sampleUser("pmo", Role.PMO)));

        doNothing().when(reportService).exportCsv(any(), any(), any(), any(), any(), any());

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "csv")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2026-01-31")
                        .param("projectId", "5")
                        .param("userId", "10"))
                .andExpect(status().isOk());

        verify(reportService).exportCsv(eq(LocalDate.of(2026, 1, 1)), eq(LocalDate.of(2026, 1, 31)),
                eq(5L), eq(10L), any(), any());
    }

    @Test
    void export_admin_shouldBeAllowed() throws Exception {
        setSecurityContext("admin", "ADMIN");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(sampleUser("admin", Role.ADMIN)));

        doNothing().when(reportService).exportCsv(any(), any(), any(), any(), any(), any());

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "csv")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2026-01-31"))
                .andExpect(status().isOk());
    }

    @Test
    void export_withProjectFilter_shouldFilterByProject() throws Exception {
        setSecurityContext("pmo", "PMO");
        when(userRepository.findByUsername("pmo")).thenReturn(Optional.of(sampleUser("pmo", Role.PMO)));

        doNothing().when(reportService).exportCsv(any(), any(), any(), any(), any(), any());

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "csv")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2026-01-31")
                        .param("projectId", "5"))
                .andExpect(status().isOk());

        verify(reportService).exportCsv(any(), any(), eq(5L), isNull(), any(), any());
    }

    @Test
    void export_withUserFilter_shouldFilterByUser() throws Exception {
        setSecurityContext("pmo", "PMO");
        when(userRepository.findByUsername("pmo")).thenReturn(Optional.of(sampleUser("pmo", Role.PMO)));

        doNothing().when(reportService).exportCsv(any(), any(), any(), any(), any(), any());

        mockMvc.perform(get("/api/v1/reports/export")
                        .param("format", "csv")
                        .param("dateFrom", "2026-01-01")
                        .param("dateTo", "2026-01-31")
                        .param("userId", "10"))
                .andExpect(status().isOk());

        verify(reportService).exportCsv(any(), any(), isNull(), eq(10L), any(), any());
    }
}
