package com.qizhi.pwt.user;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.common.exception.ConflictException;
import com.qizhi.pwt.common.exception.ResourceNotFoundException;
import com.qizhi.pwt.project.ProjectService;
import com.qizhi.pwt.user.dto.PasswordChangeRequest;
import com.qizhi.pwt.user.dto.UserRequest;
import com.qizhi.pwt.user.dto.UserResponse;
import com.qizhi.pwt.user.model.User;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final String TEMP_PASSWORD_CHARS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
    private static final int TEMP_PASSWORD_LENGTH = 12;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProjectService projectService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       @Lazy ProjectService projectService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.projectService = projectService;
    }

    @Transactional
    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already exists");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Email already exists");
        }

        String tempPassword = generateTemporaryPassword();
        String hashedPassword = passwordEncoder.encode(tempPassword);

        User user = new User(
                request.getUsername(),
                request.getEmail(),
                hashedPassword,
                request.getDisplayName(),
                request.getRole()
        );
        user.setDepartment(request.getDepartment());

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Username or email already exists");
        }

        UserResponse response = toResponse(user);
        response.setTemporaryPassword(tempPassword);
        return response;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getBasicUsers() {
        return userRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return toResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.getEmail().equals(request.getEmail())) {
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new ConflictException("Email already exists");
            }
        }

        // Guard against demoting the last active admin
        if (user.getRole() == Role.ADMIN && request.getRole() != Role.ADMIN) {
            long activeAdminCount = userRepository.countByRoleAndActive(Role.ADMIN, true);
            if (activeAdminCount <= 1) {
                throw new ConflictException("Cannot change role of the last System Administrator");
            }
        }

        user.setEmail(request.getEmail());
        user.setDisplayName(request.getDisplayName());
        user.setRole(request.getRole());
        user.setDepartment(request.getDepartment());

        user = userRepository.save(user);
        return toResponse(user);
    }

    @Transactional
    public void deactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.getActive()) {
            throw new ConflictException("User is already inactive");
        }

        if (user.getRole() == Role.ADMIN) {
            // Pessimistic write lock prevents concurrent deactivations from both seeing count=1
            List<User> lockedAdmins = userRepository.findActiveByRoleWithLock(Role.ADMIN, true);
            if (lockedAdmins.size() <= 1) {
                throw new ConflictException("Cannot deactivate the last System Administrator");
            }
        }

        // Reassign active projects if deactivating a PM or PMO
        if (user.getRole() == Role.PM || user.getRole() == Role.PMO) {
            Long currentUserId = getCurrentUserId();

            if (user.getId().equals(currentUserId)) {
                // Self-deactivation: find another active PM or PMO as fallback
                User fallback = findFallbackPmOrPmo(currentUserId);
                Long newPmId = fallback != null ? fallback.getId() : null;
                projectService.reassignProjectsOnUserDeactivation(user.getId(), newPmId);
            } else {
                // Deactivated by another user
                User currentUser = userRepository.findById(currentUserId)
                        .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
                if (currentUser.getRole() == Role.PMO) {
                    // PMO performing deactivation: reassign to them (PMO can serve as PM)
                    projectService.reassignProjectsOnUserDeactivation(user.getId(), currentUserId);
                } else {
                    // ADMIN performing deactivation: find PM/PMO fallback or null
                    User fallback = findFallbackPmOrPmo(currentUserId);
                    Long newPmId = fallback != null ? fallback.getId() : null;
                    projectService.reassignProjectsOnUserDeactivation(user.getId(), newPmId);
                }
            }
        }

        user.setActive(false);
        userRepository.save(user);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("Current user not found"))
                    .getId();
        }
        throw new IllegalStateException("No authenticated user found");
    }

    /**
     * Find any active PM or PMO user as a fallback project PM, excluding the specified user ID.
     * Returns null if no eligible user is found.
     */
    private User findFallbackPmOrPmo(Long excludeUserId) {
        for (User u : userRepository.findByRoleAndActive(Role.PMO, true)) {
            if (!u.getId().equals(excludeUserId)) return u;
        }
        for (User u : userRepository.findByRoleAndActive(Role.PM, true)) {
            if (!u.getId().equals(excludeUserId)) return u;
        }
        return null;
    }

    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(UserDetails userDetails, PasswordChangeRequest request) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole().name(),
                user.getDepartment(),
                user.getActive(),
                user.getCreatedAt()
        );
    }

    private String generateTemporaryPassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(TEMP_PASSWORD_LENGTH);

        // Guarantee at least one of each character type
        sb.append(TEMP_PASSWORD_CHARS.charAt(random.nextInt(26))); // uppercase
        sb.append(TEMP_PASSWORD_CHARS.charAt(26 + random.nextInt(26))); // lowercase
        sb.append(TEMP_PASSWORD_CHARS.charAt(52 + random.nextInt(10))); // digit
        sb.append(TEMP_PASSWORD_CHARS.charAt(62 + random.nextInt(8))); // special

        // Fill remaining with random chars
        for (int i = 4; i < TEMP_PASSWORD_LENGTH; i++) {
            sb.append(TEMP_PASSWORD_CHARS.charAt(random.nextInt(TEMP_PASSWORD_CHARS.length())));
        }

        // Shuffle to avoid predictable prefix pattern
        for (int i = TEMP_PASSWORD_LENGTH - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char tmp = sb.charAt(i);
            sb.setCharAt(i, sb.charAt(j));
            sb.setCharAt(j, tmp);
        }

        return sb.toString();
    }
}
