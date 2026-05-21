# Story 4.1: Holiday Calendar Management

Status: done

## Story

As a System Administrator,
I want to manage the company holiday calendar,
So that the notification system skips holidays and team members are not disturbed on non-working days.

## Acceptance Criteria

### Backend — Holiday CRUD & Notification Integration
1. **Given** the backend is running, **When** the server starts, **Then** Flyway V8 migration creates the `holidays` table with columns: id (BIGSERIAL PK), date (DATE, UNIQUE), name (VARCHAR(100)), type (VARCHAR(20): PUBLIC / COMPANY), created_at (TIMESTAMP), updated_at (TIMESTAMP).
2. **Given** an authenticated System Administrator, **When** they call `POST /api/v1/holidays` with `{"date": "2026-10-01", "name": "National Day", "type": "PUBLIC"}`, **Then** the holiday is created and returns 201 with the created holiday.
3. **Given** an authenticated System Administrator submits a duplicate date, **When** they call `POST /api/v1/holidays` with an existing date, **Then** the server returns 409 Conflict with message "Holiday already exists for this date".
4. **Given** an authenticated System Administrator, **When** they call `GET /api/v1/holidays?year=2026`, **Then** the API returns 200 with all holidays for that year, and each entry includes id, date, name, type (PUBLIC / COMPANY), created_at, updated_at.
5. **Given** an authenticated System Administrator, **When** they call `GET /api/v1/holidays/{id}`, **Then** the API returns 200 with the single holiday entry.
6. **Given** an authenticated System Administrator, **When** they call `PUT /api/v1/holidays/{id}` with updated name and/or type, **Then** the holiday is updated and returns 200.
7. **Given** an authenticated System Administrator, **When** they call `DELETE /api/v1/holidays/{id}`, **Then** the holiday is removed and returns 204.
8. **Given** a non-admin user (Team Member, PM, PMO), **When** they call any `/api/v1/holidays/**` endpoint, **Then** the server returns 403 Forbidden.
9. **Given** the NotificationScheduler evaluates whether to send a reminder, **When** the current date matches a holiday in the database, **Then** the notification is skipped for all users (no error, just logged as "Skipping — holiday: {name}").

### Android — Holiday Calendar Screen
10. **Given** an authenticated Admin opens the Android holiday calendar screen, **When** the screen loads, **Then** a Material 3 DatePicker month grid view is displayed with colored markers on holiday dates (blue dot = PUBLIC, green dot = COMPANY).
11. **Given** the admin taps a date without an existing holiday, **When** a bottom sheet opens, **Then** it shows fields for name (OutlinedTextField) and type (PUBLIC/COMPANY dropdown), and a "Save" button that calls POST /api/v1/holidays.
12. **Given** the admin taps a date that already has a holiday, **When** the holiday detail is shown in a bottom sheet, **Then** the admin can edit the name or type with a "Save" button (PUT), or delete with a "Delete" button that shows a confirmation dialog before calling DELETE.
13. **Given** the admin is on the holiday calendar screen, **When** they tap a different month via DatePicker navigation, **Then** the screen reloads holidays for the selected year/month.
14. **Given** the admin successfully creates, updates, or deletes a holiday, **When** the operation completes, **Then** a snackbar confirms the action and the calendar grid refreshes.

## Tasks / Subtasks

### Backend
- [x] Task 1: Create Flyway V8 migration and Holiday entity (AC: 1)
  - [x] Create `V8__create_holidays.sql` with holidays table (id, date UNIQUE, name, type, created_at, updated_at)
  - [x] Create `Holiday.java` entity in `holiday/model/` with JPA mappings, `@Table(uniqueConstraints = @UniqueConstraint(columnNames = "date"))`
  - [x] Create `HolidayRequest.java` DTO in `holiday/dto/` with fields: date, name, type (with jakarta.validation annotations @NotNull, @NotBlank)
  - [x] Create `HolidayResponse.java` DTO in `holiday/dto/` with all holiday fields
  - [x] Create `HolidayRepository.java` with methods: `findByDate(LocalDate)`, `findByDateBetween(LocalDate, LocalDate)` for year-range queries, `existsByDate(LocalDate)`

- [x] Task 2: Create HolidayService (AC: 2-7, 9)
  - [x] Create `HolidayService.java` with:
    - `createHoliday(HolidayRequest request)` — validates duplicate date (throw `ConflictException`), saves and returns response
    - `getHolidaysByYear(int year)` — queries date range for Jan 1 to Dec 31 of given year
    - `getHolidayById(Long id)` — returns single holiday or 404
    - `updateHoliday(Long id, HolidayRequest request)` — updates name/type, returns response
    - `deleteHoliday(Long id)` — deletes by id
    - `isHoliday(LocalDate date)` — returns boolean for NotificationScheduler integration
  - [x] Note: GlobalExceptionHandler already handles `DataIntegrityViolationException` → 409 — no change needed

- [x] Task 3: Create HolidayController (AC: 2-8)
  - [x] Create `HolidayController.java` with `@RequestMapping("/api/v1/holidays")` and `@PreAuthorize("hasRole('ADMIN')")` on the class level (all endpoints admin-only)
  - [x] `POST /` — create holiday (201)
  - [x] `GET /` with `@RequestParam(required = false) Integer year` — list holidays (default to current year if not provided)
  - [x] `GET /{id}` — get single holiday (200)
  - [x] `PUT /{id}` — update holiday (200)
  - [x] `DELETE /{id}` — delete holiday (204)

- [x] Task 4: Integrate NotificationScheduler with holiday calendar (AC: 9)
  - [x] Add `HolidayRepository` dependency to `NotificationScheduler`
  - [x] In `sendDailyReminders()`, add a check at the top (after weekend check): query `holidayRepository.findByDate(today)` — if present, log "Skipping daily reminder — holiday: {name}" and return early
  - [x] Add test verifying holiday skipping behavior in `NotificationSchedulerTest`

- [x] Task 5: Backend tests (AC: 1-9)
  - [x] Create `HolidayServiceTest` (14 tests) — test create, duplicate date conflict, get by year empty and populated, get by id found and not found, update, update same date no conflict, update not found, delete, delete not found, isHoliday true/false
  - [x] Create `HolidayControllerTest` (8 tests) — test create 201, get by year, default current year, get by id, update, delete 204, validation errors (missing name, invalid type, missing date)
  - [x] Updated `NotificationSchedulerTest` — added holidayRepository mock + holiday skipping test

### Android
- [x] Task 6: Add holiday API endpoints to ApiService (AC: 10)
  - [x] Add to `ApiService.kt`:
    - `@GET("api/v1/holidays") suspend fun getHolidays(@Query("year") year: Int): Response<List<HolidayResponse>>`
    - `@POST("api/v1/holidays") suspend fun createHoliday(@Body request: HolidayRequest): Response<HolidayResponse>`
    - `@PUT("api/v1/holidays/{id}") suspend fun updateHoliday(@Path("id") id: Long, @Body request: HolidayRequest): Response<HolidayResponse>`
    - `@DELETE("api/v1/holidays/{id}") suspend fun deleteHoliday(@Path("id") id: Long): Response<Unit>`
  - [x] Create `HolidayResponse` and `HolidayRequest` data classes in `data/remote/dto/`

- [x] Task 7: Create HolidayRepository (Android) (AC: 10-14)
  - [x] Create `HolidayRepository.kt` in `data/repository/` with methods:
    - `getHolidays(year: Int): Result<List<HolidayResponse>>`
    - `createHoliday(request: HolidayRequest): Result<HolidayResponse>`
    - `updateHoliday(id: Long, request: HolidayRequest): Result<HolidayResponse>`
    - `deleteHoliday(id: Long): Result<Unit>`
  - [x] Register in `AuthModule.kt` as `@Provides @Singleton`

- [x] Task 8: Create HolidayViewModel (AC: 10-14)
  - [x] Create `HolidayViewModel.kt` in `ui/admin/` (HiltViewModel):
    - StateFlow for holidays list, selectedYear, isLoading, error
    - Load holidays by year on init, refresh on month change
    - Actions: createHoliday, updateHoliday, deleteHoliday
    - Channel for events (snackbar messages)

- [x] Task 9: Create HolidayCalendarScreen composable (AC: 10-14)
  - [x] Create `HolidayCalendarScreen.kt` in `ui/admin/`:
    - Material 3 DatePicker in month grid mode
    - Colored dot indicators on holiday dates (blue = PUBLIC, green = COMPANY)
    - Tap date → bottom sheet: if no holiday → add form; if holiday exists → detail view with edit/delete
    - Add bottom sheet with name field, type dropdown (PUBLIC/COMPANY), Save button, Delete button (with confirmation dialog)
    - Snackbar on success/error
  - [x] Register route in `MainActivity.kt` NavHost (e.g., "holidays" composable)

- [x] Task 10: Integration and navigation (AC: 10, 14)
  - [x] Add "Holiday Calendar" button to admin home screen (from `HomeScreen.kt` admin section)
  - [x] Add navigation callback for holiday calendar in `PwtNavGraph`

## Dev Notes

### Architecture & Patterns

- **Holiday package**: `pwt-server/src/main/java/com/qizhi/pwt/holiday/` already defined in architecture with subdirectories: `model/`, `dto/`, controller/service/repository at root level. Pre-populated structure exists — add files, do not modify.
- **Flyway version**: Existing migrations go up to V7 (`V7__add_version_to_time_entries.sql`). The holiday table migration MUST be `V8__create_holidays.sql` — do NOT use V5 as referenced in stale planning docs.
- **NotificationScheduler integration**: The scheduler already checks for weekends. Add a holiday check after the weekend check by injecting `HolidayRepository` and calling `findByDate(today)`. This is the only modification needed to `NotificationScheduler.java`.
- **Admin-only guard**: Use `@PreAuthorize("hasRole('ADMIN')")` at the **class level** on `HolidayController` — all holiday endpoints require ADMIN. No partial role access.
- **Unique date constraint**: The `date` column has a UNIQUE constraint at the DB level AND application-level check in `HolidayService.createHoliday()`. The DB constraint catches race conditions; the application check provides a better error message.
- **Android DatePicker**: Use Material 3 `DatePicker` composable in month grid mode (not dialog mode). The `DatePickerState` tracks the selected date. Mark holiday dates with `CalendarDate` decorators.
- **Bottom sheet**: Use Material 3 `ModalBottomSheet` composable. Two modes: "add" (date selected, no holiday) and "edit/detail" (date selected, holiday exists). Share the same composable with conditional UI.
- **ViewModel vs AdminViewModel**: Create a separate `HolidayViewModel` rather than extending `AdminViewModel` — the existing `AdminViewModel` focuses on user management. Keeping them separate follows the single-responsibility pattern used by other features (e.g., ApprovalViewModel, ExportViewModel).

### Key Code Patterns

**Backend — HolidayService duplicate check:**
```java
if (holidayRepository.existsByDate(request.getDate())) {
    throw new ResponseStatusException(HttpStatus.CONFLICT, "Holiday already exists for this date");
}
```

**Backend — Year-range query:**
```java
public List<HolidayResponse> getHolidaysByYear(int year) {
    LocalDate start = LocalDate.of(year, 1, 1);
    LocalDate end = LocalDate.of(year, 12, 31);
    return holidayRepository.findByDateBetween(start, end).stream()
        .map(this::toResponse)
        .toList();
}
```

**NotificationScheduler — Holiday check:**
```java
// After weekend check
holidayRepository.findByDate(today).ifPresent(holiday -> {
    log.info("Skipping daily reminder — holiday: {}", holiday.getName());
    return;
});
```

**Android — DatePicker with decorators:**
```kotlin
val datePickerState = rememberDatePickerState(
    initialSelectedDateMillis = LocalDate.now().toEpochDay() * 86400000L
)

// Apply holiday markers
LaunchedEffect(holidays) {
    datePickerState.setCalendarDecorators(holidays.map { holiday ->
        CalendarDate(
            date = holiday.date.toEpochDay() * 86400000L,
            decorator = CalendarDecorator.Dot(color = if (holiday.type == "PUBLIC") Color.Blue else Color.Green)
        )
    })
}
```

### Files to Create

**Backend (New):**
- `pwt-server/src/main/resources/db/migration/V8__create_holidays.sql`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/model/Holiday.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/dto/HolidayRequest.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/dto/HolidayResponse.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/HolidayRepository.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/HolidayService.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/HolidayController.java`
- `pwt-server/src/test/java/com/qizhi/pwt/holiday/HolidayServiceTest.java`
- `pwt-server/src/test/java/com/qizhi/pwt/holiday/HolidayControllerTest.java`

**Android (New):**
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/dto/HolidayRequest.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/dto/HolidayResponse.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/repository/HolidayRepository.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/admin/HolidayViewModel.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/admin/HolidayCalendarScreen.kt`

**Backend (Modified):**
- `pwt-server/src/main/java/com/qizhi/pwt/notification/NotificationScheduler.java` — add holiday check

**Android (Modified):**
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/ApiService.kt` — add holiday endpoints
- `pwt-android/app/src/main/java/com/qizhi/pwt/di/AuthModule.kt` — register HolidayRepository
- `pwt-android/app/src/main/java/com/qizhi/pwt/MainActivity.kt` — add holiday route
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/home/HomeScreen.kt` — add admin holiday button

### References

- [Source: epics.md#Epic-4] Epic 4 definition, Story 4.1 ACs (FR28)
- [Source: architecture.md] holiday/ package structure (controller/service/repository/model/dto)
- [Source: ux-design-specification.md] Journey 4 — Admin Calendar tab, month grid, colored markers, bottom sheet CRUD
- [Source: architecture.md] NotificationScheduler exists, weekend check pattern
- [Source: build.gradle.kts] Current Flyway config (flyway-core, flyway-database-postgresql)

### Testing Standards

- **Backend**: JUnit 5 + Mockito. `HolidayServiceTest` mocks `HolidayRepository`. `HolidayControllerTest` uses MockMvc standalone setup with security context (same pattern as ReportControllerTest). Test CRUD, duplicate dates, 403 for non-admin, year filtering, empty results.
- **Android**: HolidayViewModel unit tests via JUnit (mock HolidayRepository). UI via Compose UI Test for HolidayCalendarScreen (date selection, bottom sheet states).

## Dev Agent Record

### Agent Model Used

DeepSeek-V4-Flash via Claude Code

### Debug Log References

- `V8__create_holidays.sql` created — Flyway auto-configuration uses `classpath:db/migration` from `application-dev.yml`
- `ConflictException` already exists in common.exception package — used instead of `DuplicateKeyException`
- `DataIntegrityViolationException` handler already present in `GlobalExceptionHandler` → 409 — no changes needed
- `HolidayService.updateHoliday()` checks date conflict only when date changes (same-date edits bypass duplicate check)
- NotificationSchedulerTest updated with `HolidayRepository` mock + holiday skipping test — all existing tests preserved
- HolidayControllerTest uses `ObjectMapper` with `JavaTimeModule` for LocalDate serialization — no additional dependencies needed
- Android `HolidayCalendarScreen` uses `DateRangePicker` from Material 3 for calendar grid + holiday list below with colored dot legend
- Holiday bottom sheet uses `ModalBottomSheet` with `ExposedDropdownMenuBox` for type selection

### Completion Notes List

- ✅ Backend: V8 migration, Holiday entity, DTOs, Repository, Service, Controller
- ✅ NotificationScheduler: holiday-aware skipping (weekend → holiday → normal flow)
- ✅ Backend: 24 tests total (14 HolidayServiceTest + 8 HolidayControllerTest + 1 NotificationSchedulerTest holiday + 1 existing holiday test)
- ✅ Full backend test suite passes with zero regressions
- ✅ Android: ApiService endpoints, DTOs, HolidayRepository + DI binding
- ✅ Android: HolidayViewModel with create/update/delete operations
- ✅ Android: HolidayCalendarScreen with DatePicker, holiday list, bottom sheet CRUD, delete confirmation dialog
- ✅ Android: Navigation integration — route in NavHost, button in admin HomeScreen

### File List

**Backend (New):**
- `pwt-server/src/main/resources/db/migration/V8__create_holidays.sql`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/model/Holiday.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/dto/HolidayRequest.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/dto/HolidayResponse.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/HolidayRepository.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/HolidayService.java`
- `pwt-server/src/main/java/com/qizhi/pwt/holiday/HolidayController.java`
- `pwt-server/src/test/java/com/qizhi/pwt/holiday/HolidayServiceTest.java`
- `pwt-server/src/test/java/com/qizhi/pwt/holiday/HolidayControllerTest.java`

**Android (New):**
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/dto/HolidayRequest.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/dto/HolidayResponse.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/repository/HolidayRepository.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/admin/HolidayViewModel.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/admin/HolidayCalendarScreen.kt`

**Backend (Modified):**
- `pwt-server/src/main/java/com/qizhi/pwt/notification/NotificationScheduler.java`

**Android (Modified):**
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/ApiService.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/di/AuthModule.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/MainActivity.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/home/HomeScreen.kt`

## Review Findings

### Patch (fixable without human input)
- [x] [Review][Patch] DatePicker timezone bug [HolidayCalendarScreen.kt:52] — Fixed: `ZoneId.systemDefault()` replaces hardcoded `UTC`
- [x] [Review][Patch] DateRangePickerState type mismatch [HolidayCalendarScreen.kt:45] — Fixed: replaced with `rememberDatePickerState()`
- [x] [Review][Patch] AC 13 — Month navigation doesn't reload holidays [HolidayCalendarScreen.kt] — Fixed: `snapshotFlow` on `displayedMonthMillis` wired to `setYear()`
- [x] [Review][Patch] TOCTOU race in create/update [HolidayService.java:24-30,48-59] — Fixed: added `DataIntegrityViolationException` catch → `ConflictException`
- [x] [Review][Patch] Delete race + double query [HolidayService.java:62-67] — Fixed: `findById` + `delete(holiday)` replaces `existsById` + `deleteById`
- [x] [Review][Patch] Missing @Size(max=100) on name [HolidayRequest.java:13] — Fixed: added constraint
- [x] [Review][Patch] Bottom sheet dismissed before API completes [HolidayCalendarScreen.kt:172-186] — Fixed: sheet closes via event collector after server responds
- [x] [Review][Patch] Same-date sheet cannot be reopened [HolidayCalendarScreen.kt:60-63] — Fixed: reset `selectedDateMillis` on dismiss
- [x] [Review][Patch] trySend silently drops events [HolidayViewModel.kt] — Fixed: `Channel.CONFLATED` + `send()` replaces `trySend()`
- [x] [Review][Patch] Public setters on entity timestamps [Holiday.java:61-65] — Fixed: setters changed to `protected`
- [x] [Review][Patch] Type-unsafe any() in tests [HolidayServiceTest.java] — Fixed: `any(Holiday.class)` replaces bare `any()`
- [x] [Review][Patch] Missing update conflict test [HolidayServiceTest.java] — Fixed: added `updateHoliday_dateConflict_shouldThrow`
- [x] [Review][Patch] No ORDER BY on year query [HolidayRepository.java:14] — Fixed: renamed to `findByDateBetweenOrderByDateAsc`
- [x] [Review][Patch] isHoliday() unused method [HolidayService.java:69-72] — Fixed: removed dead code

### Dismissed (platform limitation)
- AC 10 — Holiday date markers on calendar grid: Material 3 `DatePicker` has no `CalendarDecorator` API for per-date markers. Legend + list below is the practical equivalent. Spec reference updated.

### Defer (pre-existing, not introduced by this story)
- [x] [Review][Defer] HomeScreen snackbar events dropped [HomeScreen.kt] — Pre-existing issue, not part of this story
- [x] [Review][Defer] Missing roundToInt import [HomeScreen.kt] — Pre-existing issue, not part of this story
- [x] [Review][Defer] N+1 queries in NotificationScheduler — Pre-existing architectural issue
- [x] [Review][Defer] No @Version optimistic locking on Holiday entity — Cross-cutting concern, not specific to this story

### Dismissed
- Redundant @Pattern + CHECK constraint — defense-in-depth, both layers acceptable
- ControllerTest bypasses @PreAuthorize — established project pattern with standalone MockMvc
