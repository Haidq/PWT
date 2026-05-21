package com.qizhi.pwt.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.GlobalExceptionHandler;
import com.qizhi.pwt.user.dto.PasswordChangeRequest;
import com.qizhi.pwt.user.dto.UserRequest;
import com.qizhi.pwt.user.dto.UserResponse;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private UserResponse sampleUser() {
        return new UserResponse(1L, "admin", "admin@pwt.local", "System Administrator",
                "ADMIN", null, true, Instant.now());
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
    void createUser_shouldReturn201() throws Exception {
        UserRequest request = new UserRequest("jwang", "jwang@pwt.local", "Wang Jiawei", Role.PM, "Engineering");
        UserResponse response = sampleUser();
        response.setTemporaryPassword("TempPass123!");

        when(userService.createUser(any(UserRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void getAllUsers_shouldReturn200() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(sampleUser()));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("admin"));
    }

    @Test
    void getUserById_shouldReturn200() throws Exception {
        when(userService.getUserById(1L)).thenReturn(sampleUser());

        mockMvc.perform(get("/api/v1/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void updateUser_shouldReturn200() throws Exception {
        UserRequest request = new UserRequest("admin", "admin@new.pwt.local", "Admin Updated", Role.ADMIN, null);
        UserResponse updated = new UserResponse(1L, "admin", "admin@new.pwt.local", "Admin Updated",
                "ADMIN", null, true, Instant.now());

        when(userService.updateUser(eq(1L), any(UserRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/v1/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@new.pwt.local"));
    }

    @Test
    void deactivateUser_shouldReturn204() throws Exception {
        doNothing().when(userService).deactivateUser(1L);

        mockMvc.perform(delete("/api/v1/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void createUser_withDuplicateUsername_shouldReturn409() throws Exception {
        UserRequest request = new UserRequest("existing", "email@pwt.local", "Existing", Role.TEAM_MEMBER, null);
        when(userService.createUser(any(UserRequest.class)))
                .thenThrow(new com.qizhi.pwt.common.exception.ConflictException("Username already exists"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void createUser_withDuplicateEmail_shouldReturn409() throws Exception {
        UserRequest request = new UserRequest("newuser", "admin@pwt.local", "New User", Role.TEAM_MEMBER, null);
        when(userService.createUser(any(UserRequest.class)))
                .thenThrow(new com.qizhi.pwt.common.exception.ConflictException("Email already exists"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void changePassword_shouldReturn200() throws Exception {
        setSecurityContext("admin", "ADMIN");

        PasswordChangeRequest request = new PasswordChangeRequest("oldPass", "newPass123!");

        mockMvc.perform(put("/api/v1/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void changePassword_withWrongPassword_shouldReturn400() throws Exception {
        setSecurityContext("admin", "ADMIN");
        doThrow(new IllegalArgumentException("Current password is incorrect"))
                .when(userService).changePassword(any(UserDetails.class), any(PasswordChangeRequest.class));

        PasswordChangeRequest request = new PasswordChangeRequest("wrong", "newPass123!");

        mockMvc.perform(put("/api/v1/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deactivateUser_lastAdmin_shouldReturn409() throws Exception {
        doThrow(new com.qizhi.pwt.common.exception.ConflictException("Cannot deactivate the last System Administrator"))
                .when(userService).deactivateUser(1L);

        mockMvc.perform(delete("/api/v1/users/1"))
                .andExpect(status().isConflict());
    }
}
