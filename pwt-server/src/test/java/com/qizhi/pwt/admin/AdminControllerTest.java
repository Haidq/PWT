package com.qizhi.pwt.admin;

import com.qizhi.pwt.admin.dto.AdminSummaryResponse;
import com.qizhi.pwt.common.exception.GlobalExceptionHandler;
import com.qizhi.pwt.project.ProjectRepository;
import com.qizhi.pwt.project.dto.ProjectResponse;
import com.qizhi.pwt.project.model.Project;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.timeentry.dto.TimeEntryResponse;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.dto.UserResponse;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private AdminService adminService;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AdminController controller = new AdminController(adminService, projectRepository, userRepository);
        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getProjects_shouldReturn200() throws Exception {
        User pm = new User("pm", "pm@test.com", "hash", "PM User", Role.PM);
        pm.setId(1L);
        Project project = new Project("Project A", "PROJ-A", "Test project");
        project.setId(1L);
        project.setPmUser(pm);
        project.getMembers().add(pm);

        when(projectRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(project));

        mockMvc.perform(get("/api/v1/admin/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Project A"))
                .andExpect(jsonPath("$[0].code").value("PROJ-A"))
                .andExpect(jsonPath("$[0].pmName").value("PM User"))
                .andExpect(jsonPath("$[0].memberCount").value(1));
    }

    @Test
    void getEntries_shouldReturn200() throws Exception {
        TimeEntryResponse entry = new TimeEntryResponse(
                1L, 1L, "Project A", LocalDate.of(2026, 5, 19), 480,
                "Work", "PENDING", null, null, null);
        entry.setUserId(1L);
        entry.setUserName("John Doe");

        when(adminService.getEntries(any(), any(), any(), any())).thenReturn(List.of(entry));

        mockMvc.perform(get("/api/v1/admin/entries")
                        .param("projectId", "1")
                        .param("userId", "2")
                        .param("dateFrom", "2026-05-01")
                        .param("dateTo", "2026-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userName").value("John Doe"))
                .andExpect(jsonPath("$[0].durationMinutes").value(480));
    }

    @Test
    void getEntries_withoutFilters_shouldReturn200() throws Exception {
        when(adminService.getEntries(any(), any(), any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/admin/entries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getUsers_shouldReturn200() throws Exception {
        User user = new User("admin", "admin@test.com", "hash", "Admin User", Role.ADMIN);
        user.setId(1L);
        when(userRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("admin"))
                .andExpect(jsonPath("$[0].role").value("ADMIN"));
    }

    @Test
    void getSummary_shouldReturn200() throws Exception {
        when(adminService.getSummary()).thenReturn(new AdminSummaryResponse(100, 85, 12, 250, 7));

        mockMvc.perform(get("/api/v1/admin/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(100))
                .andExpect(jsonPath("$.activeUsers").value(85))
                .andExpect(jsonPath("$.activeProjects").value(12))
                .andExpect(jsonPath("$.entriesToday").value(250))
                .andExpect(jsonPath("$.pendingApprovalsCount").value(7));
    }

    @Test
    void getProjects_emptyList_shouldReturn200() throws Exception {
        when(projectRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/admin/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getUsers_shouldIncludeInactive() throws Exception {
        User activeUser = new User("active", "active@test.com", "hash", "Active User", Role.TEAM_MEMBER);
        activeUser.setId(1L);
        User inactiveUser = new User("inactive", "inactive@test.com", "hash", "Inactive User", Role.TEAM_MEMBER);
        inactiveUser.setId(2L);
        inactiveUser.setActive(false);

        when(userRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(activeUser, inactiveUser));

        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].active").value(true))
                .andExpect(jsonPath("$[1].active").value(false));
    }
}
