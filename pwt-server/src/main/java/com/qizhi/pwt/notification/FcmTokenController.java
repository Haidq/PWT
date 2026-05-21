package com.qizhi.pwt.notification;

import com.qizhi.pwt.notification.dto.FcmTokenRequest;
import com.qizhi.pwt.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.qizhi.pwt.common.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/v1/fcm-token")
@Tag(name = "FCM Tokens", description = "FCM device token registration endpoint")
public class FcmTokenController {

    private final FcmService fcmService;
    private final UserRepository userRepository;

    public FcmTokenController(FcmService fcmService, UserRepository userRepository) {
        this.fcmService = fcmService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Register FCM device token", description = "Registers a Firebase Cloud Messaging token for the authenticated user's device.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token registered successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<Void> registerToken(
            @Valid @RequestBody FcmTokenRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        fcmService.registerToken(currentUserId, request.getToken(), request.getDeviceName());
        return ResponseEntity.ok().build();
    }

    private Long getCurrentUserId(UserDetails userDetails) {
        var user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", userDetails.getUsername()));
        return user.getId();
    }
}
