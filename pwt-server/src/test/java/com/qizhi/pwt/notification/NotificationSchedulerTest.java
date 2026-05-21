package com.qizhi.pwt.notification;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.holiday.HolidayRepository;
import com.qizhi.pwt.holiday.model.Holiday;
import com.qizhi.pwt.notification.model.FcmToken;
import com.qizhi.pwt.projectmember.ProjectMemberRepository;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.timeentry.model.TimeEntry;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationSchedulerTest {

    private static final ZoneId ZONE = ZoneId.of("UTC");

    @Mock
    private UserRepository userRepository;
    @Mock
    private TimeEntryRepository timeEntryRepository;
    @Mock
    private FcmTokenRepository fcmTokenRepository;
    @Mock
    private ProjectMemberRepository projectMemberRepository;
    @Mock
    private FcmService fcmService;
    @Mock
    private HolidayRepository holidayRepository;

    private NotificationScheduler scheduler;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(
                LocalDate.of(2026, 5, 18).atStartOfDay(ZONE).toInstant(), ZONE); // Monday
        scheduler = new NotificationScheduler(
                userRepository, timeEntryRepository, fcmTokenRepository,
                projectMemberRepository, fcmService, holidayRepository, fixedClock);
    }

    @Test
    void sendDailyReminders_shouldSkipOnWeekend() {
        // Saturday: 2026-05-23
        scheduler.sendDailyReminders(LocalDate.of(2026, 5, 23));

        verify(userRepository, never()).findByRoleAndActive(any(), anyBoolean());
        verify(fcmService, never()).sendNotification(anyLong(), any(), any(), any(), anyList());
    }

    @Test
    void sendDailyReminders_shouldSkipOnHoliday() {
        LocalDate holidayDate = LocalDate.of(2026, 10, 1);
        when(holidayRepository.findByDate(holidayDate)).thenReturn(
                Optional.of(new Holiday(holidayDate, "National Day", "PUBLIC")));

        scheduler.sendDailyReminders(holidayDate);

        verify(userRepository, never()).findByRoleAndActive(any(), anyBoolean());
        verify(fcmService, never()).sendNotification(anyLong(), any(), any(), any(), anyList());
    }

    @Test
    void sendDailyReminders_shouldSkipUsersWithEntries() {
        User user = createUser(1L);
        when(userRepository.findByRoleAndActive(Role.TEAM_MEMBER, true))
                .thenReturn(List.of(user));
        when(timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(
                eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(new TimeEntry())); // has entries

        scheduler.sendDailyReminders(LocalDate.of(2026, 5, 18));

        verify(fcmService, never()).sendNotification(anyLong(), any(), any(), any(), anyList());
    }

    @Test
    void sendDailyReminders_shouldSkipUsersWithoutToken() {
        User user = createUser(1L);
        when(userRepository.findByRoleAndActive(Role.TEAM_MEMBER, true))
                .thenReturn(List.of(user));
        when(timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(
                eq(1L), any(LocalDate.class)))
                .thenReturn(List.of()); // no entries
        when(fcmTokenRepository.findByUserId(1L))
                .thenReturn(List.of()); // no tokens

        scheduler.sendDailyReminders(LocalDate.of(2026, 5, 18));

        verify(fcmService, never()).sendNotification(anyLong(), any(), any(), any(), anyList());
    }

    @Test
    void sendDailyReminders_shouldSendToUserWithoutEntries() {
        User user = createUser(1L);
        when(userRepository.findByRoleAndActive(Role.TEAM_MEMBER, true))
                .thenReturn(List.of(user));
        when(timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(
                eq(1L), any(LocalDate.class)))
                .thenReturn(List.of()); // no entries
        FcmToken token = new FcmToken(user, "fcm-token-123", "Pixel 7");
        when(fcmTokenRepository.findByUserId(1L))
                .thenReturn(List.of(token));
        when(projectMemberRepository.countByUserId(1L))
                .thenReturn(3L);

        scheduler.sendDailyReminders(LocalDate.of(2026, 5, 18));

        verify(fcmService).sendNotification(
                eq(1L),
                eq("Time to log your hours"),
                eq("Log today's hours for 3 project(s)"),
                eq("pwt://time-entry"),
                eq(List.of("fcm-token-123")));
    }

    @Test
    void sendDailyReminders_shouldHandleMultipleUsers() {
        User userWithEntries = createUser(1L);
        User userWithoutEntries = createUser(2L);
        User userWithoutToken = createUser(3L);

        when(userRepository.findByRoleAndActive(Role.TEAM_MEMBER, true))
                .thenReturn(List.of(userWithEntries, userWithoutEntries, userWithoutToken));

        when(timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(
                eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(new TimeEntry())); // has entries → skip
        when(timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(
                eq(2L), any(LocalDate.class)))
                .thenReturn(List.of()); // no entries → send
        when(timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(
                eq(3L), any(LocalDate.class)))
                .thenReturn(List.of()); // no entries

        when(fcmTokenRepository.findByUserId(2L))
                .thenReturn(List.of(new FcmToken(createUser(2L), "token-2", null)));
        when(fcmTokenRepository.findByUserId(3L))
                .thenReturn(List.of()); // no token → skip

        when(projectMemberRepository.countByUserId(2L)).thenReturn(2L);

        scheduler.sendDailyReminders(LocalDate.of(2026, 5, 18));

        // Only user 2 should get a notification
        verify(fcmService, times(1)).sendNotification(
                eq(2L), anyString(), anyString(), anyString(), anyList());
    }

    private static User createUser(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }
}
