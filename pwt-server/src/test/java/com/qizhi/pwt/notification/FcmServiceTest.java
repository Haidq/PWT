package com.qizhi.pwt.notification;

import com.qizhi.pwt.notification.model.FcmToken;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FcmServiceTest {

    @Mock
    private FcmTokenRepository fcmTokenRepository;

    private FcmService fcmService;

    @Captor
    private ArgumentCaptor<FcmToken> tokenCaptor;

    @BeforeEach
    void setUp() {
        // FcmService with no service account key path → dry-run mode
        fcmService = new FcmService(fcmTokenRepository);
        fcmService.init(); // triggers dry-run mode since serviceAccountKeyPath is null
    }

    @Test
    void registerToken_shouldCreateNewToken_whenNotExists() {
        when(fcmTokenRepository.findByToken("new-token")).thenReturn(Optional.empty());

        fcmService.registerToken(1L, "new-token", "Pixel 7");

        verify(fcmTokenRepository).save(tokenCaptor.capture());
        FcmToken saved = tokenCaptor.getValue();
        assertEquals(1L, saved.getUser().getId());
        assertEquals("new-token", saved.getToken());
        assertEquals("Pixel 7", saved.getDeviceName());
    }

    @Test
    void registerToken_shouldUpdateExistingToken_whenSameUser() {
        User existingUser = new User();
        existingUser.setId(1L);
        FcmToken existing = new FcmToken(existingUser, "existing-token", null);
        existing.setId(100L);

        when(fcmTokenRepository.findByToken("existing-token")).thenReturn(Optional.of(existing));

        fcmService.registerToken(1L, "existing-token", "Pixel 8");

        verify(fcmTokenRepository).save(existing);
        assertEquals("Pixel 8", existing.getDeviceName());
        assertEquals(1L, existing.getUser().getId());
    }

    @Test
    void registerToken_shouldUpdateUserId_whenTokenReassigned() {
        User oldUser = new User();
        oldUser.setId(2L);
        FcmToken existing = new FcmToken(oldUser, "shared-token", null);
        existing.setId(100L);
        // Simulate the token was previously registered to user 2, now user 1 is using it
        doAnswer(invocation -> {
            FcmToken saved = invocation.getArgument(0);
            assertEquals(1L, saved.getUser().getId());
            return saved;
        }).when(fcmTokenRepository).save(any(FcmToken.class));

        when(fcmTokenRepository.findByToken("shared-token")).thenReturn(Optional.of(existing));

        fcmService.registerToken(1L, "shared-token", null);

        verify(fcmTokenRepository).save(existing);
        assertEquals(1L, existing.getUser().getId());
    }

    @Test
    void sendNotification_inDryRunMode_shouldNotThrow() {
        // Dry-run: enabled = false (no service account key)
        // Should just log, not throw or call Firebase
        assertDoesNotThrow(() ->
            fcmService.sendNotification(1L, "Title", "Body", "pwt://time-entry", java.util.List.of("token"))
        );
    }

    @Test
    void sendNotification_withEmptyTokens_shouldNotThrow() {
        assertDoesNotThrow(() ->
            fcmService.sendNotification(1L, "Title", "Body", "pwt://time-entry", java.util.List.of())
        );
    }
}
