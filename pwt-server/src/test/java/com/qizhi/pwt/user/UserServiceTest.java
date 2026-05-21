package com.qizhi.pwt.user;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.project.ProjectService;
import com.qizhi.pwt.user.dto.PasswordChangeRequest;
import com.qizhi.pwt.user.dto.UserRequest;
import com.qizhi.pwt.user.dto.UserResponse;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectService projectService;

    private PasswordEncoder passwordEncoder;
    private UserService userService;
    private AutoCloseable securityContextMock;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, passwordEncoder, projectService);
    }

    @Test
    void createUser_withValidData_shouldSucceed() {
        UserRequest request = new UserRequest("jwang", "jwang@pwt.local", "Wang Jiawei", Role.PM, "Engineering");
        User savedUser = new User("jwang", "jwang@pwt.local", "hashed-password", "Wang Jiawei", Role.PM);
        savedUser.setId(2L);
        savedUser.setDepartment("Engineering");

        when(userRepository.existsByUsername("jwang")).thenReturn(false);
        when(userRepository.findByEmail("jwang@pwt.local")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.createUser(request);

        assertEquals("jwang", response.getUsername());
        assertEquals("PM", response.getRole());
        assertNotNull(response.getTemporaryPassword());
        assertTrue(response.getTemporaryPassword().length() >= 8);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_withDuplicateUsername_shouldThrowConflict() {
        UserRequest request = new UserRequest("admin", "other@pwt.local", "Other", Role.TEAM_MEMBER, null);

        when(userRepository.existsByUsername("admin")).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.createUser(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_withDuplicateEmail_shouldThrowConflict() {
        UserRequest request = new UserRequest("newuser", "admin@pwt.local", "New User", Role.TEAM_MEMBER, null);

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.findByEmail("admin@pwt.local")).thenReturn(Optional.of(new User()));

        assertThrows(ConflictException.class, () -> userService.createUser(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void deactivateLastAdmin_shouldThrowConflict() {
        User admin = new User("admin", "admin@pwt.local", "hash", "Admin", Role.ADMIN);
        admin.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findActiveByRoleWithLock(Role.ADMIN, true)).thenReturn(List.of(admin));

        assertThrows(ConflictException.class, () -> userService.deactivateUser(1L));
    }

    @Test
    void deactivateNonLastAdmin_shouldSucceed() {
        User admin = new User("admin2", "admin2@pwt.local", "hash", "Admin2", Role.ADMIN);
        admin.setId(2L);

        User otherAdmin = new User("admin1", "admin1@pwt.local", "hash", "Admin1", Role.ADMIN);
        otherAdmin.setId(1L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
        when(userRepository.findActiveByRoleWithLock(Role.ADMIN, true)).thenReturn(List.of(otherAdmin, admin));

        userService.deactivateUser(2L);

        assertFalse(admin.getActive());
        verify(userRepository).save(admin);
    }

    @Test
    void deactivateTeamMember_shouldSucceed() {
        User member = new User("user1", "user1@pwt.local", "hash", "User One", Role.TEAM_MEMBER);
        member.setId(3L);

        when(userRepository.findById(3L)).thenReturn(Optional.of(member));

        userService.deactivateUser(3L);

        assertFalse(member.getActive());
        verify(userRepository).save(member);
    }

    @Test
    void changePassword_withCorrectCurrentPassword_shouldSucceed() {
        String currentHash = passwordEncoder.encode("oldPass123");
        User user = new User("jwang", "jwang@pwt.local", currentHash, "Wang Jiawei", Role.PM);
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        PasswordChangeRequest request = new PasswordChangeRequest("oldPass123", "newPass456!");
        userService.changePassword(1L, request);

        assertTrue(passwordEncoder.matches("newPass456!", user.getPasswordHash()));
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_withWrongCurrentPassword_shouldThrow() {
        String currentHash = passwordEncoder.encode("oldPass123");
        User user = new User("jwang", "jwang@pwt.local", currentHash, "Wang Jiawei", Role.PM);
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        PasswordChangeRequest request = new PasswordChangeRequest("wrongPassword", "newPass456!");

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(1L, request));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockSecurityContext(String username) {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn(username);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void deactivatePM_byPMO_shouldReassignProjects() {
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(5L);

        User pmoUser = new User("pmouser", "pmo@test.com", "hash", "PMO User", Role.PMO);
        pmoUser.setId(1L);

        mockSecurityContext("pmouser");
        when(userRepository.findByUsername("pmouser")).thenReturn(Optional.of(pmoUser));
        when(userRepository.findById(5L)).thenReturn(Optional.of(pmUser));
        when(userRepository.findById(1L)).thenReturn(Optional.of(pmoUser));

        userService.deactivateUser(5L);

        assertFalse(pmUser.getActive());
        verify(projectService).reassignProjectsOnUserDeactivation(5L, 1L);
        verify(userRepository).save(pmUser);
    }

    @Test
    void deactivatePMO_selfDeactivation_withFallback_shouldReassignToOtherPMO() {
        User selfPmo = new User("selfpmo", "self@test.com", "hash", "Self PMO", Role.PMO);
        selfPmo.setId(1L);

        User otherPmo = new User("otherpmo", "other@test.com", "hash", "Other PMO", Role.PMO);
        otherPmo.setId(2L);

        mockSecurityContext("selfpmo");
        when(userRepository.findByUsername("selfpmo")).thenReturn(Optional.of(selfPmo));
        when(userRepository.findById(1L)).thenReturn(Optional.of(selfPmo));
        when(userRepository.findByRoleAndActive(Role.PMO, true)).thenReturn(List.of(selfPmo, otherPmo));

        userService.deactivateUser(1L);

        assertFalse(selfPmo.getActive());
        verify(projectService).reassignProjectsOnUserDeactivation(1L, 2L);
        verify(userRepository).save(selfPmo);
    }

    @Test
    void deactivatePMO_selfDeactivation_noFallback_shouldSetNull() {
        User selfPmo = new User("selfpmo", "self@test.com", "hash", "Self PMO", Role.PMO);
        selfPmo.setId(1L);

        mockSecurityContext("selfpmo");
        when(userRepository.findByUsername("selfpmo")).thenReturn(Optional.of(selfPmo));
        when(userRepository.findById(1L)).thenReturn(Optional.of(selfPmo));
        when(userRepository.findByRoleAndActive(Role.PMO, true)).thenReturn(List.of(selfPmo));

        userService.deactivateUser(1L);

        assertFalse(selfPmo.getActive());
        verify(projectService).reassignProjectsOnUserDeactivation(1L, null);
        verify(userRepository).save(selfPmo);
    }

    @Test
    void deactivatePM_selfDeactivation_shouldSearchPMAndPMOFallback() {
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(5L);

        User otherPm = new User("otherpm", "otherpm@test.com", "hash", "Other PM", Role.PM);
        otherPm.setId(6L);

        mockSecurityContext("pmuser");
        when(userRepository.findByUsername("pmuser")).thenReturn(Optional.of(pmUser));
        when(userRepository.findById(5L)).thenReturn(Optional.of(pmUser));
        when(userRepository.findByRoleAndActive(Role.PMO, true)).thenReturn(List.of());
        when(userRepository.findByRoleAndActive(Role.PM, true)).thenReturn(List.of(pmUser, otherPm));

        userService.deactivateUser(5L);

        assertFalse(pmUser.getActive());
        verify(projectService).reassignProjectsOnUserDeactivation(5L, 6L);
        verify(userRepository).save(pmUser);
    }

    @Test
    void deactivatePM_byAdmin_shouldFindFallbackPmOrPmo() {
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(5L);

        User adminUser = new User("admin", "admin@test.com", "hash", "Admin", Role.ADMIN);
        adminUser.setId(1L);

        User otherPmo = new User("otherpmo", "other@test.com", "hash", "Other PMO", Role.PMO);
        otherPmo.setId(2L);

        mockSecurityContext("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(userRepository.findById(5L)).thenReturn(Optional.of(pmUser));
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));
        when(userRepository.findByRoleAndActive(Role.PMO, true)).thenReturn(List.of(otherPmo));

        userService.deactivateUser(5L);

        assertFalse(pmUser.getActive());
        verify(projectService).reassignProjectsOnUserDeactivation(5L, 2L);
        verify(userRepository).save(pmUser);
    }

    @Test
    void deactivatePM_shouldThrowWhenAlreadyInactive() {
        User pmUser = new User("pmuser", "pm@test.com", "hash", "PM User", Role.PM);
        pmUser.setId(5L);
        pmUser.setActive(false);

        when(userRepository.findById(5L)).thenReturn(Optional.of(pmUser));

        assertThrows(ConflictException.class, () -> userService.deactivateUser(5L));
        verify(userRepository, never()).save(any());
    }

    @Test
    void temporaryPassword_shouldBeValid() {
        UserRequest request = new UserRequest("newuser", "new@pwt.local", "New User", Role.TEAM_MEMBER, null);
        User savedUser = new User("newuser", "new@pwt.local", "hash", "New User", Role.TEAM_MEMBER);
        savedUser.setId(3L);

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.findByEmail("new@pwt.local")).thenReturn(Optional.empty());
        User[] capturedUser = new User[1];
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(3L);
            capturedUser[0] = saved;
            return saved;
        });

        UserResponse response = userService.createUser(request);
        String tempPw = response.getTemporaryPassword();

        assertNotNull(tempPw);
        assertEquals(12, tempPw.length());
        // Should contain at least one of each character type
        assertTrue(tempPw.matches(".*[A-Z].*"), "Should contain uppercase");
        assertTrue(tempPw.matches(".*[a-z].*"), "Should contain lowercase");
        assertTrue(tempPw.matches(".*[0-9].*"), "Should contain digit");
        assertTrue(tempPw.matches(".*[!@#$%^&*].*"), "Should contain special char");

        // Verify password was hashed before storage
        assertTrue(passwordEncoder.matches(tempPw, capturedUser[0].getPasswordHash()));
    }
}
