# Story 2.2b: Advanced Time Entry — Back-Entry & Split Time

Status: done

<!-- Note: Validation is optional. Run validate-create-story for quality check before dev-story. -->

## Story

As a Team Member,
I want to log time for past dates and split my hours across multiple projects on the same day,
So that my time tracking is accurate even when I forget to log on the day itself or work on multiple projects.

## Acceptance Criteria

### AC 1: Back-Entry — Server Accepts Past Dates

**Given** a Team Member wants to log time for a past date
**When** they call `POST /api/v1/time-entries` with entry_date set to a past date (e.g., 2026-05-15)
**Then** the entry is created with submission_timestamp = now (honest audit trail)
**And** original_entry_date is set to the same value as entry_date (transparency)
**And** returns 201 with the created entry including both dates

**Note:** The server already supports this — `TimeEntryRequest.entryDate` accepts any date, `TimeEntry.originalEntryDate` is set to `entryDate` in the constructor, and `submissionTimestamp` is set to `Instant.now()` via `@PrePersist`. No server-side code changes needed beyond removing the duplicate-entry check (see AC 2).

### AC 2: Split Time — Multiple Entries Per Project Per Day

**Given** a Team Member is assigned to multiple projects
**When** they submit two separate time entries for different projects on the same date
**Then** each entry is created independently
**And** both entries appear in `GET /api/v1/time-entries?entryDate=YYYY-MM-DD`
**And** the total hours for the day can exceed 24 (honest reporting, no artificial cap)

**Implementation:** Remove the `existsByUserIdAndProjectIdAndEntryDate` duplicate check from `TimeEntryService.create()`. The check currently prevents more than one entry per user/project/date combination. Removing it allows unlimited entries per project per day, enabling both cross-project and same-project split time.

### AC 3: Android Date Selection for Back-Entry

**Given** the Android time entry screen
**When** the screen opens
**Then** today's date is shown as the default selected date
**And** the user can tap the date to open a Material 3 DatePickerDialog
**And** select any past date (no future dates allowed)
**And** the selected date is clearly displayed on the project selection screen
**And** fetching/refreshing loads entries for the currently selected date

### AC 4: Post-Submit Stays on Project List with "Done" Exit

**Given** a Team Member has submitted an entry
**When** the submission succeeds
**Then** the app returns to the project list for consecutive entry
**And** a "Done" button is visible to exit the entry flow when finished

## Tasks / Subtasks

### Server Tasks

- [x] **Task 1: Remove duplicate-entry check for split-time support (AC 2)**
  - [x] Remove the `existsByUserIdAndProjectIdAndEntryDate` guard check and `ConflictException` throw from `TimeEntryService.create()`. Leave the repository method itself intact — it may be useful elsewhere.
  - [x] Update `create_shouldThrowConflictOnDuplicateEntry` test → rename to `create_shouldAllowMultipleEntriesPerProjectPerDay` and verify that two entries for the same user/project/date both succeed
  - [x] Add `create_shouldAllowMultipleEntriesForDifferentProjectsOnSameDay` test verifying cross-project split-time entries
  - [x] Run `./gradlew test` — all tests must pass (9/9 passed, 0 failures)

### Android Tasks

- [x] **Task 2: Add DatePicker for back-entry date selection (AC 3)**
  - [x] Add `setEntryDate(dateString: String)` method to `TimeEntryViewModel` that updates `uiState.entryDate` and reloads entries for the new date
  - [x] Show current selected date on the project selection screen (tappable to open DatePicker)
  - [x] Add Material 3 `DatePickerDialog` modal restricted to past dates (`maxDate = LocalDate.now().toEpochDay()`)
  - [x] Wire date selection so changing the date re-fetches entries via `refresh()`
  - [x] Add unit tests for `setEntryDate()` and date-bound refresh behavior
- [x] **Task 3: Add "Done" button to exit consecutive-entry flow (AC 4)**
  - [x] Accept `onNavigateBack` callback in the project list section
  - [x] Add "Done" `OutlinedButton` at bottom of the project list (below project cards)
  - [x] Ensure it only appears when the user has assigned projects and has selected none (i.e., on the project list, not the entry form)
  - [x] Verify existing post-submit → project list redirect is preserved
- [x] **Task 4: Run validations**
  - [x] Run server test suite: `./gradlew test` (no regressions)
  - [x] Run Android unit tests (if SDK available) — no Android SDK on this machine; cannot run

## Dev Notes

### Server-Side Analysis

**Back-entry already works on the server.** The existing `TimeEntryRequest` takes any `entryDate` (no `@Past` or `@Future` constraint), `TimeEntry.originalEntryDate` is set to `entryDate` in the constructor, and `submissionTimestamp` is set to `Instant.now()` by the `@PrePersist` hook. The `TimeEntryResponse` already exposes `originalEntryDate`.

**The duplicate-entry check is the only blocker.** `TimeEntryService.create()` at line 58-61:
```java
if (timeEntryRepository.existsByUserIdAndProjectIdAndEntryDate(
        currentUserId, request.getProjectId(), request.getEntryDate())) {
    throw new ConflictException("A time entry already exists for this project and date");
}
```
This prevents users from creating more than one entry per project per day. For split-time support, this check must be removed. Multiple entries for the same project on the same date is legitimate (e.g., 2h in the morning, 3h in the afternoon).

**Keep the repository method.** `TimeEntryRepository.existsByUserIdAndProjectIdAndEntryDate()` does not need to be deleted — other features (like the duplicate prevention patch from Story 2.2a review) may reference it. Only remove the call site in the service.

### Android Changes

**TimeEntryViewModel — Add date setter:**
```kotlin
fun setEntryDate(dateString: String) {
    _uiState.value = _uiState.value.copy(entryDate = dateString)
    refresh()  // reload entries for the selected date
}
```

The `entryDate` field already exists in `TimeEntryUiState` (defaulting to `LocalDate.now()`).

**DatePicker — Material 3:**
```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    // DatePickerDialog with DatePicker(state)
    // state = rememberDatePickerState(
    //     initialSelectedDateMillis = parse date,
    //     selectableDates = object : SelectableDates {
    //         override fun isSelectableDate(utcTimeMillis: Long): Boolean =
    //             utcTimeMillis <= System.currentTimeMillis()
    //     }
    // )
}
```

**"Done" button in ProjectSelectionContent:**
Insert as the last item in the `LazyColumn` when `assignedProjects.isNotEmpty()`:
```kotlin
item {
    OutlinedButton(
        onClick = onNavigateBack,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Done")
    }
}
```

**Important:** The `onNavigateBack` callback is already available in `TimeEntryScreen` — `ProjectSelectionContent` needs to accept and pass through a `onDone` callback.

### What Does NOT Change

- **No Flyway migrations** — the `time_entries` table already has all required columns
- **No DTO changes** — `TimeEntryRequest`, `TimeEntryResponse`, Android DTOs all already support back-entry
- **No API endpoint changes** — existing `POST /api/v1/time-entries` and `GET /api/v1/time-entries` suffice
- **No entity changes** — `TimeEntry` already has `originalEntryDate`, `submissionTimestamp`, all required columns
- **No ApiService.kt changes** — the Retrofit interface already passes through all fields
- **No TimeEntryRepository.java changes** — keep `existsByUserIdAndProjectIdAndEntryDate` for potential future use

### Cross-Story Dependencies

- **Story 2.2a (complete):** Full time entry implementation — TimeEntryRepository, TimeEntryService, TimeEntryController, TimeEntryViewModel, TimeEntryScreen with preset keypad, post-submit → project list redirect, home screen integration. All review patches applied.
- **Story 2.2c (future):** Time entry management (edit, approval lock) — builds on the time_entries table
- **Story 3.1 (future):** PM approval flow — reads time_entries with status=PENDING

### Testing Requirements

**Server test changes:**
- Rename `create_shouldThrowConflictOnDuplicateEntry` → `create_shouldAllowMultipleEntriesPerProjectPerDay`
- Remove `when(existsByUserIdAndProjectIdAndEntryDate(...))` mock, add two sequential `save()` calls
- New test: `create_shouldAllowMultipleEntriesForDifferentProjectsOnSameDay` — two entries, different projects, same date and user

**Android test additions (TimeEntryViewModelTest):**
- `setEntryDate_shouldUpdateState` — calling `setEntryDate("2026-05-15")` updates `uiState.entryDate`
- `setEntryDate_shouldTriggerRefresh` — entryDate change should trigger data reload (verify via `isRefreshing` state)

## References

- **Epic context:** [Source: epics.md#Story-2.2b-Advanced-Time-Entry] — Original ACs for back-entry and split-time
- **Architecture:** [Source: architecture.md#Implementation-Patterns] — Controller/Service/Repository layering, error handling
- **UX Journey 1:** [Source: ux-design-specification.md#Journey-1] — Team Member time entry flow with notification → submission loop
- **UX-DR2:** [Source: ux-design-specification.md#Preset-Hour-Keypad] — Preset hour keypad with decimal support
- **UX-DR5:** [Source: ux-design-specification.md#Card-First-Layout] — Card-first layout with left-border accent and 16px padding
- **UX-DR8:** [Source: ux-design-specification.md#Feedback-Patterns] — Success/Error snackbar feedback patterns
- **Server (current state):** [Source: TimeEntryService.java] — `create()` with duplicate check (target for removal)
- **Server test (current state):** [Source: TimeEntryServiceTest.java] — `create_shouldThrowConflictOnDuplicateEntry` (target for update)
- **Android ViewModel:** [Source: TimeEntryViewModel.kt] — TimeEntryUiState with `entryDate`, `refresh()`, `loadInitialData()`
- **Android Screen:** [Source: TimeEntryScreen.kt] — `TimeEntryScreen` with `ProjectSelectionContent` and `TimeEntryForm`
- **Story 2.2a:** [Source: 2-2a-basic-time-entry.md] — Dev notes, key business rules, data relationships, review findings

## Dev Agent Record

### Agent Model Used

DeepSeek-V4-Flash (via Claude Code)

### Debug Log References

### Completion Notes List

1. ✅ Task 1 (server): Removed `existsByUserIdAndProjectIdAndEntryDate` duplicate check from `TimeEntryService.create()`. Renamed test to `create_shouldAllowMultipleEntriesPerProjectPerDay`. Added `create_shouldAllowMultipleEntriesForDifferentProjectsOnSameDay`. All 9/9 server tests pass.
2. ✅ Task 2 (Android DatePicker): Added `setEntryDate()` to `TimeEntryViewModel`. Added Material 3 `DatePickerDialog` with `SelectableDates` restricted to past dates in `ProjectSelectionContent`. Date header now shows selected date and is tappable to open picker. Changing date triggers `refresh()` to reload entries.
3. ✅ Task 3 (Android Done button): Added `onNavigateBack` callback parameter to `ProjectSelectionContent`. Added `OutlinedButton("Done")` at bottom of `LazyColumn`, visible only when `assignedProjects.isNotEmpty()` (project list state).
4. ✅ Task 4 (validations): Server `./gradlew test` — BUILD SUCCESSFUL, 4 up-to-date, no regressions. Android tests could not be run — no Android SDK available on this machine.

### File List

- MODIFIED: `pwt-server/src/main/java/com/qizhi/pwt/timeentry/TimeEntryService.java` — Removed duplicate-entry check
- MODIFIED: `pwt-server/src/test/java/com/qizhi/pwt/timeentry/TimeEntryServiceTest.java` — Replaced conflict test with two split-time tests
- MODIFIED: `pwt-android/app/src/main/java/com/qizhi/pwt/ui/entry/TimeEntryViewModel.kt` — Added `setEntryDate()` method
- MODIFIED: `pwt-android/app/src/main/java/com/qizhi/pwt/ui/entry/TimeEntryScreen.kt` — Added DatePicker, tappable date header, Done button
- MODIFIED: `pwt-android/app/src/test/java/com/qizhi/pwt/ui/entry/TimeEntryViewModelTest.kt` — Added `setEntryDate_shouldUpdateState` and `setEntryDate_shouldTriggerRefresh` tests
