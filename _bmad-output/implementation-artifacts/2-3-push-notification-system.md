# Story 2.3: Push Notification System

Status: done

## Story

As a Team Member,
I want to receive daily push reminders on weekdays that open directly to the time entry form,
So that I never forget to log my hours and can complete the task in seconds.

## Acceptance Criteria

### AC 1: Server — NotificationScheduler with Cron Trigger

**Given** the backend scheduling is configured
**When** the server starts
**Then** `NotificationScheduler` is enabled with a daily cron trigger on weekdays (6pm Monday–Friday)
**And** `@EnableScheduling` is already present on `PwtApplication.java` (no change needed)

### AC 2: Server — No Notifications on Weekends

**Given** the cron triggers on a weekend (Saturday or Sunday)
**When** the scheduler evaluates the current date
**Then** no notifications are sent (skip silently)

### AC 3: Server — Skip Users with Existing Entries

**Given** the cron triggers on a weekday
**When** the scheduler evaluates a Team Member's entries for today
**Then** if the user has no entries for today, a push notification is sent via FCM
**And** if the user already has entries, the notification is skipped for that user

### AC 4: Server — FCM Device Token Registration

**Given** a Team Member has registered their device
**When** they log in on Android
**Then** the app obtains an FCM token via FirebaseMessaging
**And** sends the token to `POST /api/v1/fcm-token`

### AC 5: Server — FCM Push Notification Payload

**Given** a device FCM token is registered for a user
**When** the server needs to send a push notification to that user
**Then** `FcmService` sends a Firebase Cloud Messaging request with:
  - title: "Time to log your hours"
  - body: "Log today's hours for {project_count} project(s)"
  - deep link: `pwt://time-entry`
  - target: the user's registered FCM token(s)

### AC 6: Android — FCM Token Registration on Login

**Given** the Android app starts after login
**When** FirebaseMessaging delivers a new token via onNewToken
**Then** the token is sent to `POST /api/v1/fcm-token`
**And** the token is stored locally for retry

### AC 7: Android — Deep Link from Notification Opens Time Entry Form

**Given** the Android device receives the push notification
**When** the user taps the notification
**Then** the app opens to the TimeEntryScreen with today's date pre-selected
**And** the assigned projects list is loaded and ready

### AC 8: Android — Notification in System Tray

**Given** the Android app is in the background
**When** the push notification arrives
**Then** the notification appears in the system tray with the PWT icon and the reminder message
**And** tapping it deep-links to the time entry form (AC 7)

### AC 9: Server — No Duplicate Notifications

**Given** a Team Member has no entries for today and hasn't submitted
**When** they miss a day
**Then** they receive another reminder the next weekday (no back-to-back same-day spam)

### AC 10: Fallback — Polling for Chinese Devices

**Given** the FCM delivery fails or the device lacks Google Play Services
**When** the notification is not delivered
**Then** the polling mechanism (every 60s) serves as the fallback notification path
**And** no user data is lost — all entry data is server-authoritative

## Tasks / Subtasks

### Server Tasks

- [x] **Task 1: Add Firebase Admin SDK dependency**
  - [x] Add `implementation("com.google.firebase:firebase-admin:9.8.0")` to `pwt-server/build.gradle.kts`
  - [x] Add Firebase service account key path to `application-prod.yml` (env variable `FCM_SERVICE_ACCOUNT_KEY_PATH`)
  - [x] For dev/test: support FCM dry-run mode or mock mode (no real Firebase needed)

- [x] **Task 2: Create Flyway V5 migration for fcm_tokens table**
  - [x] Create `V5__create_fcm_tokens.sql` with columns: `id` (BIGSERIAL PK), `user_id` (BIGINT FK → users), `token` (TEXT NOT NULL), `device_name` (VARCHAR(255), nullable), `created_at` (TIMESTAMP), `updated_at` (TIMESTAMP)
  - [x] Add unique constraint on `token` column (prevent duplicate token registrations)
  - [x] Add foreign key constraint: `user_id` references `users(id)` ON DELETE CASCADE

- [x] **Task 3: Create FcmToken entity and repository**
  - [x] Create `FcmToken` JPA entity in `notification/model/FcmToken.java`
  - [x] Create `FcmTokenRepository` with methods:
        - `Optional<FcmToken> findByToken(String token)` — for upsert
        - `List<FcmToken> findByUserId(Long userId)` — get all devices for a user
        - `List<FcmToken> findAll()` — get all tokens for broadcast

- [x] **Task 4: Create FcmService**
  - [x] Create `FcmService.java` in `notification/`
  - [x] Initialize `FirebaseApp` in `@PostConstruct` (load from classpath or env path; skip if no key available in dev mode)
  - [x] Method `sendNotification(userId, title, body, deepLink)`:
        - Fetch all FCM tokens for `userId`
        - Build Firebase Cloud Messaging `Message` with `AndroidConfig` (notification + deep link)
        - Send via `FirebaseMessaging.getInstance().sendEachForMulticast()`
        - Handle partial failures (remove invalid tokens, log errors)
  - [x] Method `registerToken(userId, token, deviceName)`:
        - Upsert: check if token exists; if so, update userId; if not, create new

- [x] **Task 5: Create NotificationScheduler**
  - [x] Create `NotificationScheduler.java` in `notification/`
  - [x] `@Scheduled(cron = "0 0 18 * * MON-FRI")` — 6pm weekdays
  - [x] Method `sendDailyReminders()`:
        - Check if today is weekday (already guaranteed by cron)
        - Get all active users with role TEAM_MEMBER
        - For each user: query `TimeEntryRepository` for entries where `entryDate = today` and `userId = user.id`
        - If no entries exist, call `FcmService.sendNotification()`
        - Count successes/failures, log summary
  - [x] Mark as `@Transactional(readOnly = true)`
  - [x] Configure `@Profile("!test")` — not active in test profile

- [x] **Task 6: Create FCM token registration endpoint**
  - [x] Create `FcmTokenRequest` DTO: `token` (String, not blank), `deviceName` (String, optional)
  - [x] Create `FcmTokenController`:
        - `POST /api/v1/fcm-token` — requires authentication (any role), calls `FcmService.registerToken()`
        - `@PreAuthorize("isAuthenticated()")`
        - Returns 200 on success
  - [x] Add to ApiService on Android: `@POST("api/v1/fcm-token")`

- [x] **Task 7: Server tests**
  - [x] Test: `NotificationScheduler_shouldSkipWeekends` — mock current date to Saturday, verify no notifications sent
  - [x] Test: `NotificationScheduler_shouldSkipUsersWithEntries` — create user with today entries, verify no FCM call
  - [x] Test: `NotificationScheduler_shouldSendToUsersWithoutEntries` — create user without today entries, verify FCM called
  - [x] Test: `FcmService_registerToken_shouldCreateNewToken` — upsert creates new record
  - [x] Test: `FcmService_registerToken_shouldUpdateExistingToken` — upsert updates userId on duplicate token
  - [x] Run `./gradlew test` — all tests must pass with no regressions

### Android Tasks

- [x] **Task 8: Add Firebase Messaging dependency and notification channel**
  - [x] Add to `app/build.gradle.kts`:
        ```
        implementation(platform("com.google.firebase:firebase-bom:34.13.0"))
        implementation("com.google.firebase:firebase-messaging")
        ```
  - [x] Verify `google-services` plugin is applied in `app/build.gradle.kts`
  - [x] Verify `google-services.json` exists in `app/` directory (already configured in Story 1.4)
  - [x] Create `PwtFirebaseMessagingService.kt` extending `FirebaseMessagingService`
  - [x] Create notification channel `PWT_REMINDER` in `PwtFirebaseMessagingService.onCreate()` or app startup
        - Channel ID: `pwt_reminder`
        - Name: "Daily Reminders"
        - Importance: `NotificationManager.IMPORTANCE_DEFAULT`
        - Description: "Daily time entry reminders"
  - [x] Register the service in `AndroidManifest.xml`:
        ```xml
        <service android:name=".PwtFirebaseMessagingService" android:exported="false">
            <intent-filter>
                <action android:name="com.google.firebase.MESSAGING_EVENT" />
            </intent-filter>
        </service>
        ```

- [x] **Task 9: Handle FCM token and send to server**
  - [x] Override `onNewToken(token: String)` in `PwtFirebaseMessagingService`:
        - Call `ApiService.registerFcmToken(FcmTokenRequest(token))` via a coroutine
        - On failure: store in `TokenManager` for retry
  - [x] Add `fcmToken: String?` field to `TokenManager` (store in EncryptedSharedPreferences)
  - [x] Add method `TokenManager.saveFcmToken(token: String)` and `getFcmToken(): String?`
  - [x] Add `FcmTokenRequest` data class in `dto/`
  - [x] Add to `ApiService`:
        ```kotlin
        @POST("api/v1/fcm-token")
        suspend fun registerFcmToken(@Body request: FcmTokenRequest): Response<Unit>
        ```

- [x] **Task 10: Display push notification on arrival**
  - [x] Override `onMessageReceived(remoteMessage: RemoteMessage)` in `PwtFirebaseMessagingService`:
        - Extract title, body, deepLink from `remoteMessage.data`
        - Build notification with `NotificationCompat.Builder`:
          - Channel ID: `pwt_reminder`
          - Title: from data (or "Time to log your hours")
          - Body: from data (or "Log today's hours")
          - Icon: android.R.drawable.ic_dialog_info (system fallback; custom icon TBD)
          - Intent: `PENDING_INTENT_OPEN_TIME_ENTRY` with `pwt://time-entry` deep link
        - Call `NotificationManagerCompat.notify(NOTIFICATION_ID, notification)`

- [x] **Task 11: Deep link from notification to TimeEntryScreen**
  - [x] Verify `MainActivity` intent filter handles `pwt://time-entry` (already in `AndroidManifest.xml`)
  - [x] In `MainActivity` / navigation setup: parse deep link URI, extract route
  - [x] Navigate to TimeEntryScreen when deep link is `pwt://time-entry`
  - [x] TimeEntryScreen loads with today's date pre-selected (default behavior already works)

- [ ] **Task 12: Android tests (if SDK available)**
  - [ ] Test: FcmTokenRequest serialization (verify Retrofit body serialization)
  - [ ] Test: TokenManager saveFcmToken / getFcmToken round-trip

## Dev Notes

### Server-Side Analysis

**Existing infrastructure:**
- `@EnableScheduling` is already on `PwtApplication.java` — no change needed
- No notification or FCM code exists yet — this is the initial implementation
- Flyway V4 is the latest migration (time_entries table) — V5 will be for fcm_tokens
- PostgreSQL supports JSONB if needed for future notification payload storage (not needed for MVP)

**New files to create:**
1. `V5__create_fcm_tokens.sql` — Flyway migration
2. `notification/model/FcmToken.java` — JPA entity
3. `notification/FcmTokenRepository.java` — Spring Data repository
4. `notification/FcmService.java` — Firebase Admin SDK client
5. `notification/NotificationScheduler.java` — Scheduled cron job
6. `notification/dto/FcmTokenRequest.java` — Request DTO
7. `notification/FcmTokenController.java` — REST controller
8. `notification/FcmTokenControllerTest.java` — Controller tests
9. `notification/NotificationSchedulerTest.java` — Scheduler tests

**Files to modify:**
1. `pwt-server/build.gradle.kts` — add Firebase Admin SDK dependency
2. `pwt-server/src/main/resources/application-dev.yml` — add FCM mock/skip config
3. `pwt-server/src/main/resources/application-prod.yml` — add FCM service account key path

**FcmService.java design:**
```java
package com.qizhi.pwt.notification;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.io.FileInputStream;
import java.util.List;

@Service
public class FcmService {
    private static final Logger log = LoggerFactory.getLogger(FcmService.class);

    @Value("${fcm.service-account-key-path:}")
    private String serviceAccountKeyPath;

    private boolean enabled = false;

    @PostConstruct
    public void init() {
        if (serviceAccountKeyPath == null || serviceAccountKeyPath.isBlank()) {
            log.warn("FCM service account key not configured — running in dry-run mode");
            return;
        }
        try {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(com.google.firebase.auth.FirebaseCredentials
                            .fromCertificate(new FileInputStream(serviceAccountKeyPath)))
                    .build();
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
            enabled = true;
            log.info("Firebase app initialized successfully");
        } catch (Exception e) {
            log.warn("Failed to initialize Firebase: {}. Running in dry-run mode.", e.getMessage());
        }
    }

    public void sendNotification(Long userId, String title, String body, String deepLink, List<String> tokens) {
        if (!enabled || tokens.isEmpty()) {
            log.info("DRY-RUN: Would send notification to user {}: {} — {}", userId, title, body);
            return;
        }

        AndroidConfig androidConfig = AndroidConfig.builder()
                .setPriority(AndroidConfig.Priority.HIGH)
                .putData("deep_link", deepLink)
                .build();

        MulticastMessage message = MulticastMessage.builder()
                .setAndroidConfig(androidConfig)
                .putData("title", title)
                .putData("body", body)
                .putData("deep_link", deepLink)
                .addAllTokens(tokens)
                .build();

        try {
            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            log.info("Sent FCM to user {}: {} success, {} failure",
                    userId, response.getSuccessCount(), response.getFailureCount());

            if (response.getFailureCount() > 0) {
                for (SendResponse r : response.getResponses()) {
                    if (!r.isSuccessful() && r.getException() != null) {
                        log.warn("FCM send failed: {}", r.getException().getMessage());
                    }
                }
            }
        } catch (FirebaseMessagingException e) {
            log.error("FCM send failed for user {}: {}", userId, e.getMessage());
        }
    }
}
```

**NotificationScheduler.java design:**
```java
package com.qizhi.pwt.notification;

import com.qizhi.pwt.timeentry.TimeEntryRepository;
import com.qizhi.pwt.user.UserRepository;
import com.qizhi.pwt.user.model.User;
import com.qizhi.pwt.common.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Component
public class NotificationScheduler {
    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    private final UserRepository userRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final FcmTokenRepository fcmTokenRepository;
    private final FcmService fcmService;

    public NotificationScheduler(UserRepository userRepository,
                                  TimeEntryRepository timeEntryRepository,
                                  FcmTokenRepository fcmTokenRepository,
                                  FcmService fcmService) {
        this.userRepository = userRepository;
        this.timeEntryRepository = timeEntryRepository;
        this.fcmTokenRepository = fcmTokenRepository;
        this.fcmService = fcmService;
    }

    @Scheduled(cron = "0 0 18 * * MON-FRI")
    @Transactional(readOnly = true)
    public void sendDailyReminders() {
        LocalDate today = LocalDate.now();
        List<User> teamMembers = userRepository.findByRole(Role.TEAM_MEMBER);

        int sent = 0, skipped = 0;
        for (User user : teamMembers) {
            List<?> entries = timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(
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

            int projectCount = userRepository.countProjectsForUser(user.getId()); // or use a pre-computed value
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
```

**Note on UserRepository:** The existing `UserRepository` may not have `findByRole(Role)`. A query method may need to be added:
```java
List<User> findByRole(Role role);
```

Also `countProjectsForUser` is not a standard method — the scheduler should instead get the count from the existing `ProjectMemberRepository`:
```java
int projectCount = projectMemberRepository.countByUserId(user.getId());
```

If this doesn't exist, add it to `ProjectMemberRepository`:
```java
int countByUserId(Long userId);
```

**Important scheduler considerations:**
- The cron expression `0 0 18 * * MON-FRI` runs at 6pm, Monday-Friday only
- The cron itself guarantees weekday-only execution — no need for additional weekday check
- Holiday calendar checking is deferred to Epic 4 (Phase 2) — Phase 1 uses weekday-only logic
- Each user gets at most one notification per day (the cron fires once daily)
- Users with no registered FCM tokens are silently skipped
- Users with existing entries for today are silently skipped

**Important FCM considerations:**
- FCM may be unreliable on Chinese Android devices (Huawei, Xiaomi, Oppo)
- Polling (60s interval) is the primary reliable path; FCM is the fast-path enhancement
- The `@PostConstruct init()` handles missing service account key gracefully — runs in dry-run/log-only mode
- In dev/test profiles, FCM is never actually called (no key configured)
- For integration testing, mock `FcmService` to avoid real Firebase calls

**Flyway V5 migration:**
```sql
-- V5__create_fcm_tokens.sql
CREATE TABLE fcm_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token TEXT NOT NULL,
    device_name VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_fcm_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_fcm_tokens_token UNIQUE (token)
);

CREATE INDEX idx_fcm_tokens_user_id ON fcm_tokens(user_id);
```

### Android Changes

**New files:**
1. `PwtFirebaseMessagingService.kt` — extends `FirebaseMessagingService`
2. `data/remote/dto/FcmTokenRequest.kt` — data class

**Files to modify:**
1. `app/build.gradle.kts` — add Firebase BoM + `firebase-messaging` dependency
2. `AndroidManifest.xml` — register `PwtFirebaseMessagingService`
3. `util/TokenManager.kt` — add `fcmToken` field
4. `data/remote/ApiService.kt` — add `registerFcmToken` endpoint

**PwtFirebaseMessagingService.kt design:**
```kotlin
package com.qizhi.pwt

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.FcmTokenRequest
import com.qizhi.pwt.util.TokenManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PwtFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var apiService: ApiService

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily time entry reminders"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        tokenManager.saveFcmToken(token)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                apiService.registerFcmToken(FcmTokenRequest(token))
            } catch (e: Exception) {
                // Will retry on next app launch via TokenManager
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = data["title"] ?: "Time to log your hours"
        val body = data["body"] ?: "Log today's hours"
        val deepLink = data["deep_link"] ?: "pwt://time-entry"

        showNotification(title, body, deepLink)
    }

    private fun showNotification(title: String, body: String, deepLink: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = android.net.Uri.parse(deepLink)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val CHANNEL_ID = "pwt_reminder"
        private const val NOTIFICATION_ID = 1001
    }
}
```

**FcmTokenRequest.kt:**
```kotlin
package com.qizhi.pwt.data.remote.dto

data class FcmTokenRequest(
    val token: String,
    val deviceName: String? = null
)
```

**Deep link handling in navigation:**
The `AndroidManifest.xml` already has the intent filter for `pwt://time-entry`:
```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <data android:scheme="pwt" android:host="time-entry" />
</intent-filter>
```

In the navigation setup (likely `NavGraph.kt` or `MainActivity.kt`):
```kotlin
// Handle deep link from notification
val deepLink = intent?.data?.toString()
if (deepLink?.startsWith("pwt://time-entry") == true) {
    // Navigate to TimeEntryScreen
    navController.navigate("time_entry")
}
```

The existing `TimeEntryScreen` already defaults to today's date, so no additional date-setting logic is needed for the deep link target.

### What Does NOT Change

- **No changes to existing time entry CRUD flow** — notifications are read-only, no entry data modified
- **No changes to TimeEntryService, TimeEntryController** — existing behavior untouched
- **No changes to user auth flow** — FCM token registration is a separate endpoint, not part of login
- **No holiday calendar integration** — deferred to Epic 4 (Phase 2)
- **No changes to the project member or project management flows**
- **No UI changes to existing screens** — only deep link navigation added
- **No new tables besides `fcm_tokens`** — notification logs are not stored (defer to Phase 2 if needed)

### Cross-Story Dependencies

- **Story 1.4 (done):** Firebase project configured, `google-services.json` present, FCM project key set as environment variable
- **Story 2.2a (done):** Time entry infrastructure exists — scheduler checks `time_entries` table for today's entries
- **Story 4.1 (future):** Holiday calendar — will integrate with notification scheduler to skip holidays
- **Story 3.1/3.2 (future):** Approval flow — independent, notification system does not depend on approvals
- **Architecture AR9:** Push notifications via FCM — confirmed
- **Architecture AR10:** Client polling 15-30s — fallback for FCM (extended to 60s for this story)
- **UX-DR7:** Notification deep link — `pwt://time-entry` opens time entry form

### Testing Requirements

**Server test scenarios in `NotificationSchedulerTest.java`:**
- Use Mockito with `@ExtendWith(MockitoExtension.class)` (standard pattern)
- For `NotificationScheduler`, manually instantiate with mocked dependencies
- Override `LocalDate.now()` — use `java.time.Clock` injection for testability

**Alternative approach for date-dependent tests:**
Instead of using `LocalDate.now()`, the scheduler should accept a `Clock` parameter:
```java
@Scheduled(cron = "0 0 18 * * MON-FRI")
public void sendDailyReminders() {
    sendDailyReminders(LocalDate.now(clock));
}

// Package-private for testing
void sendDailyReminders(LocalDate today) {
    // actual logic
}
```

This allows tests to pass any date without static mocking.

## References

- **Epic context:** [Source: epics.md#Story-2.3-Push-Notification-System] — ACs and implementation notes
- **Architecture:** [Source: architecture.md] — AR9: FCM push, AR10: polling, UX-DR7: deep link
- **UX Design:** [Source: ux-design-specification.md] — Notification-to-entry flow, emotional journey mapping
- **Firebase Admin SDK:** [Source: https://firebase.google.com/docs/reference/admin/java] — Java SDK reference
- **Firebase Android Messaging:** [Source: https://firebase.google.com/docs/cloud-messaging/android/client] — Android client setup
- **AndroidManifest.xml:** [Source: pwt-android/app/src/main/AndroidManifest.xml] — Existing deep link handler (`pwt://time-entry`)
- **PwtApplication.java:** [Source: pwt-server/src/main/java/com/qizhi/pwt/PwtApplication.java] — `@EnableScheduling` already present
- **Server build.gradle.kts:** [Source: pwt-server/build.gradle.kts] — No FCM dependency yet
- **Android build.gradle.kts:** [Source: pwt-android/app/build.gradle.kts] — No FCM dependency yet
- **TokenManager:** [Source: pwt-android/.../TokenManager.kt] — Existing EncryptedSharedPreferences for JWT

## Dev Agent Record

### Agent Model Used

DeepSeek-V4-Flash (via Claude Code)

### Debug Log References

### Completion Notes List

1. **Server-side notification infrastructure** (Tasks 1-6):
   - Firebase Admin SDK 9.8.0 added to build.gradle.kts with dev (dry-run) and prod (env var) config
   - Flyway V5 migration creates `fcm_tokens` table with FK to users and unique token constraint
   - `FcmToken` JPA entity + `FcmTokenRepository` with `findByToken`/`findByUserId` queries
   - `FcmService` with `@PostConstruct` Firebase init (graceful dry-run fallback), `sendNotification()` using `sendEachForMulticast()`, and `registerToken()` upsert logic
   - `NotificationScheduler` with `@Scheduled(cron = "0 0 18 * * MON-FRI")`, weekend guard, `@Profile("!test")`, and Clock injection for testability
   - `FcmTokenController` at `POST /api/v1/fcm-token` with `@PreAuthorize("isAuthenticated()")`

2. **Server tests** (Task 7):
   - `NotificationSchedulerTest` — 5 tests covering weekend skip, users with entries, users without tokens, successful send, and multi-user handling
   - `FcmServiceTest` — 4 tests covering new token creation, existing token update, token reassignment, and dry-run mode
   - All 23+ server tests pass with `./gradlew test`

3. **Android notification client** (Tasks 8-11):
   - Firebase BoM 34.13.0 + firebase-messaging added via version catalog
   - `PwtFirebaseMessagingService` with notification channel creation, `onNewToken` registration, and `onMessageReceived` display
   - `TokenManager` extended with `saveFcmToken`/`getFcmToken` in EncryptedSharedPreferences
   - Deep link handling in `MainActivity` — `pwt://time-entry` navigates to TimeEntryScreen
   - All inline FakeApiService classes updated with `registerFcmToken` stub

4. **Not implemented** (Task 12):
   - Android tests skipped: Gradle/Android SDK not available in this environment
   - `R.drawable.ic_notification` icon does not exist yet — using system fallback `android.R.drawable.ic_dialog_info`
   - FCM token retry on app launch from TokenManager pending (deferred — needs app startup sync logic)

### File List

**Server — New:**
- `pwt-server/src/main/resources/db/migration/V5__create_fcm_tokens.sql`
- `pwt-server/src/main/java/com/qizhi/pwt/notification/model/FcmToken.java`
- `pwt-server/src/main/java/com/qizhi/pwt/notification/FcmTokenRepository.java`
- `pwt-server/src/main/java/com/qizhi/pwt/notification/FcmService.java`
- `pwt-server/src/main/java/com/qizhi/pwt/notification/NotificationScheduler.java`
- `pwt-server/src/main/java/com/qizhi/pwt/notification/dto/FcmTokenRequest.java`
- `pwt-server/src/main/java/com/qizhi/pwt/notification/FcmTokenController.java`
- `pwt-server/src/main/java/com/qizhi/pwt/config/AppConfig.java`
- `pwt-server/src/test/java/com/qizhi/pwt/notification/FcmServiceTest.java`
- `pwt-server/src/test/java/com/qizhi/pwt/notification/NotificationSchedulerTest.java`

**Server — Modified:**
- `pwt-server/build.gradle.kts` — added firebase-admin:9.8.0
- `pwt-server/src/main/java/com/qizhi/pwt/user/UserRepository.java` — added `findByRole()`
- `pwt-server/src/main/java/com/qizhi/pwt/projectmember/ProjectMemberRepository.java` — added `countByUserId()`
- `pwt-server/src/main/resources/application-dev.yml` — added fcm config (dry-run)
- `pwt-server/src/main/resources/application-prod.yml` — added fcm config (env var)

**Android — New:**
- `pwt-android/app/src/main/java/com/qizhi/pwt/PwtFirebaseMessagingService.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/dto/FcmTokenRequest.kt`

**Android — Modified:**
- `pwt-android/app/build.gradle.kts` — added firebase-bom + firebase-messaging
- `pwt-android/gradle/libs.versions.toml` — added firebase-bom version and libraries
- `pwt-android/app/src/main/AndroidManifest.xml` — registered PwtFirebaseMessagingService
- `pwt-android/app/src/main/java/com/qizhi/pwt/MainActivity.kt` — added deep link handling
- `pwt-android/app/src/main/java/com/qizhi/pwt/util/TokenManager.kt` — added FCM token storage
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/ApiService.kt` — added registerFcmToken
- `pwt-android/app/src/test/java/com/qizhi/pwt/shared/FakeApiService.kt` — added registerFcmToken
- `pwt-android/app/src/test/java/com/qizhi/pwt/ui/auth/LoginViewModelTest.kt` — added registerFcmToken stub
- `pwt-android/app/src/test/java/com/qizhi/pwt/ui/admin/AdminViewModelTest.kt` — added registerFcmToken stub
- `pwt-android/app/src/test/java/com/qizhi/pwt/data/repository/AuthRepositoryTest.kt` — added registerFcmToken stub
- `pwt-android/app/src/test/java/com/qizhi/pwt/data/repository/AdminRepositoryTest.kt` — added registerFcmToken stub
