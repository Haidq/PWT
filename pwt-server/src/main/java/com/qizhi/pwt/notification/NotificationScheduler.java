package com.qizhi.pwt.notification;

import com.qizhi.pwt.common.Role;
import com.qizhi.pwt.holiday.HolidayRepository;
import com.qizhi.pwt.notification.model.FcmToken;
import com.qizhi.pwt.projectmember.ProjectMemberRepository;
import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Component
@Profile("!test")
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    private final UserRepository userRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final FcmTokenRepository fcmTokenRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final FcmService fcmService;
    private final HolidayRepository holidayRepository;
    private final Clock clock;

    public NotificationScheduler(UserRepository userRepository,
                                  TimeEntryRepository timeEntryRepository,
                                  FcmTokenRepository fcmTokenRepository,
                                  ProjectMemberRepository projectMemberRepository,
                                  FcmService fcmService,
                                  HolidayRepository holidayRepository,
                                  Clock clock) {
        this.userRepository = userRepository;
        this.timeEntryRepository = timeEntryRepository;
        this.fcmTokenRepository = fcmTokenRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.fcmService = fcmService;
        this.holidayRepository = holidayRepository;
        this.clock = clock;
    }

    @Scheduled(cron = "0 0 18 * * MON-FRI")
    @Transactional(readOnly = true)
    public void sendDailyReminders() {
        sendDailyReminders(LocalDate.now(clock));
    }

    // Package-private for testing — allows passing any date
    void sendDailyReminders(LocalDate today) {
        if (today.getDayOfWeek() == DayOfWeek.SATURDAY || today.getDayOfWeek() == DayOfWeek.SUNDAY) {
            log.info("Skipping daily reminder — {} is a weekend", today.getDayOfWeek());
            return;
        }

        var holidayOpt = holidayRepository.findByDate(today);
        if (holidayOpt.isPresent()) {
            log.info("Skipping daily reminder — holiday: {}", holidayOpt.get().getName());
            return;
        }

        List<com.qizhi.pwt.user.model.User> teamMembers =
                userRepository.findByRoleAndActive(Role.TEAM_MEMBER, true);

        int sent = 0, skipped = 0;
        for (var user : teamMembers) {
            var entries = timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(
                    user.getId(), today);
            if (!entries.isEmpty()) {
                skipped++;
                continue;
            }

            List<FcmToken> tokens = fcmTokenRepository.findByUserId(user.getId());
            if (tokens.isEmpty()) {
                skipped++;
                continue;
            }

            int projectCount = (int) projectMemberRepository.countByUserId(user.getId());
            fcmService.sendNotification(
                    user.getId(),
                    "Time to log your hours",
                    "Log today's hours for " + projectCount + " project(s)",
                    "pwt://time-entry",
                    tokens.stream().map(FcmToken::getToken).toList()
            );
            sent++;
        }
        log.info("Daily reminder summary: {} sent, {} skipped (no entries / no token)", sent, skipped);
    }
}
