# Story 2.2c: Time Entry Management — Edit & Approval Lock

Status: done

## Story

As a Team Member,
I want to edit my pending entries and know that approved entries cannot be changed,
So that I can correct mistakes before approval and trust the integrity of locked data.

## Acceptance Criteria

### AC 1: Server — GET Entries with Optional Status Filter

**Given** an authenticated Team Member
**When** they call `GET /api/v1/time-entries?entryDate=YYYY-MM-DD&status=PENDING`
**Then** the API returns 200 with only pending entries for that date
**And** the `status` parameter is optional (when omitted, returns all entries for the date as today)

### AC 2: Server — Update PENDING Entry

**Given** a PENDING time entry owned by the Team Member
**When** they call `PUT /api/v1/time-entries/{id}` with updated `durationMinutes` or `note`
**Then** the entry is updated and returns 200 with the updated entry
**And** the original `submissionTimestamp` is preserved (only content is updated)
**And** `updatedAt` reflects the edit time

### AC 3: Server — Block Edit of APPROVED Entry

**Given** an APPROVED time entry
**When** the Team Member calls `PUT /api/v1/time-entries/{id}`
**Then** the server returns 409 Conflict with message "Cannot modify an approved entry"

### AC 4: Server — Allow Edit of REJECTED Entry (Status Stays REJECTED)

**Given** a REJECTED time entry
**When** the Team Member calls `PUT /api/v1/time-entries/{id}` with corrections
**Then** the entry is updated and returns 200
**And** status remains REJECTED until explicitly resubmitted (resubmission handled in Epic 3)

### AC 5: Server — Ownership Check

**Given** a time entry owned by a different user
**When** another user calls `PUT /api/v1/time-entries/{id}`
**Then** the server returns 404 (not found — do not reveal existence of another user's entry)

### AC 6: Android — Edit Button on Pending/Rejected Entries

**Given** the Android time entry screen shows today's entries
**When** an entry has status PENDING or REJECTED
**Then** the entry card shows an "Edit" button

### AC 7: Android — Edit Screen with Pre-Filled Values

**Given** the Team Member taps "Edit" on a pending or rejected entry
**When** the edit screen opens
**Then** the entry form is shown with the current hours and note pre-filled
**And** the user can update hours or note and tap "Save"
**And** on success, the entry updates and shows a success snackbar
**And** returns to the project list with refreshed entries for the current date

### AC 8: Android — Approved Entry is Read-Only

**Given** the Team Member views an APPROVED entry on Android
**When** the entry detail is displayed
**Then** the entry shows with a banner "Approved — cannot be modified"
**And** no Edit or Delete button is available

## Tasks / Subtasks

### Server Tasks

- [x] **Task 1: Create TimeEntryUpdateRequest DTO**
  - [x] Create `TimeEntryUpdateRequest.java` with optional `durationMinutes` (≥1) and `note` (max 500) fields
  - [x] Add Jakarta Bean Validation annotations

- [x] **Task 2: Add GET with optional status filter**
  - [x] Add status query param to `TimeEntryController.getEntries()`
  - [x] Add `findByUserIdAndEntryDateAndStatusOrderByCreatedAtAsc` to `TimeEntryRepository`
  - [x] Update `TimeEntryService.getEntriesByDate()` to accept optional status filter
  - [x] When status is null, preserve existing behavior (return all entries for date)

- [x] **Task 3: Add update() method to TimeEntryService**
  - [x] `findById()` from JpaRepository + ownership check (userId must match current user, else 404)
  - [x] Status check: APPROVED → throw `ConflictException("Cannot modify an approved entry")`
  - [x] Status check: PENDING → update fields, keep status PENDING
  - [x] Status check: REJECTED → update fields, keep status REJECTED (no auto-resubmit)
  - [x] Preserve `submissionTimestamp` — do not overwrite
  - [x] Only update `durationMinutes` and/or `note` (ignore other fields)
  - [x] Save and return updated response

- [x] **Task 4: Add PUT endpoint to TimeEntryController**
  - [x] `PUT /api/v1/time-entries/{id}` with `@PreAuthorize` for TEAM_MEMBER/PM/PMO/ADMIN
  - [x] Call `timeEntryService.update(id, request, currentUserId)`
  - [x] Return 200 with updated `TimeEntryResponse`
  - [x] Add OpenAPI annotations

- [x] **Task 5: Server tests**
  - [x] Test: `update_shouldSucceedForPendingEntry` — update duration and note, verify preserved submissionTimestamp
  - [x] Test: `update_shouldThrowConflictForApprovedEntry` — 409 with correct message
  - [x] Test: `update_shouldSucceedForRejectedEntry_keepStatusRejected` — update, status stays REJECTED
  - [x] Test: `update_shouldThrowNotFoundForOtherUsersEntry` — 404 on ownership mismatch
  - [x] Test: `update_shouldThrowNotFoundWhenEntryDoesNotExist` — 404
  - [x] Test: `getEntriesByDate_shouldFilterByStatus` — with status param
  - [x] Run `./gradlew test` — all tests must pass

### Android Tasks

- [x] **Task 6: Add updateTimeEntry to ApiService and Repository**
  - [x] Add `@PUT("api/v1/time-entries/{id}")` to `ApiService` with `TimeEntryUpdateRequest` body
  - [x] Create `TimeEntryUpdateRequest` data class with optional `durationMinutes` and `note`
  - [x] Add `updateTimeEntry()` to `TimeEntryRepository` returning `Result<TimeEntryResponse>`

- [x] **Task 7: Add edit mode to TimeEntryViewModel**
  - [x] Add `editingEntryId: Long?` to `TimeEntryUiState` (null = not editing)
  - [x] Add `startEdit(entryId: Long)` — sets editingEntryId, pre-fills hours and note from the entry
  - [x] Add `cancelEdit()` — clears editingEntryId
  - [x] Add `updateEntry()` — calls `timeEntryRepository.updateTimeEntry()` with current hours/note
  - [x] Wire success → snackbar "Updated! ✅" → clear editingEntryId → refresh entries
  - [x] Wire failure → snackbar with error + retry

- [x] **Task 8: Add Edit button to EntryCard**
  - [x] Accept `onEdit: ((Long) -> Unit)?` parameter (null = no edit button)
  - [x] Show "Edit" `OutlinedButton` when `onEdit != null` and status is PENDING or REJECTED
  - [x] For APPROVED entries: show "Approved — cannot be modified" banner, no edit button
  - [x] Wire `onEdit` from `ProjectSelectionContent` → `viewModel.startEdit(it)`

- [x] **Task 9: Add edit form in TimeEntryScreen**
  - [x] When `editingEntryId != null`, show edit form (reuse TimeEntryForm pre-filled)
  - [x] Change submit button text to "Save"
  - [x] Add "Cancel" `OutlinedButton` that calls `viewModel.cancelEdit()`
  - [x] Ensure existing create flow is untouched when `editingEntryId == null`

- [x] **Task 10: Android tests**
  - [x] Add `FakeApiService.updateTimeEntry()` implementation
  - [x] Test: `startEdit_shouldSetEditingEntryId` — updates state correctly
  - [x] Test: `cancelEdit_shouldClearEditingEntryId`
  - [x] Test: `updateEntry_shouldSucceed` — verify event is `ShowSnackbar` with success message
  - [x] Test: `updateEntry_onError_shouldShowError` — using `shouldFail`

- [x] **Task 11: Run validations**
  - [x] Run server test suite: `./gradlew test` (no regressions)
  - [x] Run Android unit tests (if SDK available)

## Dev Notes

### Server-Side Analysis

**Current state of time_entries table (Flyway V4):**
The table already has all needed columns: `id`, `user_id`, `project_id`, `entry_date`, `duration_minutes`, `note`, `status`, `rejection_reason`, `submission_timestamp`, `original_entry_date`, `created_at`, `updated_at`. **No new Flyway migration is needed.**

**New files to create:**
1. `TimeEntryUpdateRequest.java` — DTO for update requests (only `durationMinutes` and `note`, both optional)
2. Server tests in existing `TimeEntryServiceTest.java`

**Files to modify:**
1. `TimeEntryService.java` — add `update()` method
2. `TimeEntryController.java` — add `PUT /api/v1/time-entries/{id}` endpoint and status query param
3. `TimeEntryRepository.java` — add `findByUserIdAndEntryDateAndStatusOrderByCreatedAtAsc` query method

**Update business logic in `TimeEntryService.update()`:**
```java
@Transactional
public TimeEntryResponse update(Long id, TimeEntryUpdateRequest request, Long currentUserId) {
    TimeEntry entry = timeEntryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("TimeEntry", id));

    if (!entry.getUser().getId().equals(currentUserId)) {
        throw new ResourceNotFoundException("TimeEntry", id); // 404, not 403 — hide ownership
    }

    if ("APPROVED".equals(entry.getStatus())) {
        throw new ConflictException("Cannot modify an approved entry");
    }

    if (request.getDurationMinutes() != null) {
        entry.setDurationMinutes(request.getDurationMinutes());
    }
    if (request.getNote() != null) {
        entry.setNote(request.getNote());
    }
    // submissionTimestamp is NOT touched — audit trail preserved
    // status stays as-is: PENDING stays PENDING, REJECTED stays REJECTED

    entry = timeEntryRepository.save(entry);
    return toResponse(entry);
}
```

**Status filter for GET:**
The existing `getEntriesByDate` method currently calls `findByUserIdAndEntryDateOrderByCreatedAtAsc`. Add an optional `status` parameter. If status is provided, use `findByUserIdAndEntryDateAndStatusOrderByCreatedAtAsc`. Otherwise use the existing method for backward compatibility.

```java
@Transactional(readOnly = true)
public List<TimeEntryResponse> getEntriesByDate(LocalDate entryDate, Long currentUserId, String status) {
    List<TimeEntry> entries;
    if (status != null && !status.isBlank()) {
        entries = timeEntryRepository.findByUserIdAndEntryDateAndStatusOrderByCreatedAtAsc(
                currentUserId, entryDate, status);
    } else {
        entries = timeEntryRepository.findByUserIdAndEntryDateOrderByCreatedAtAsc(currentUserId, entryDate);
    }
    return entries.stream().map(this::toResponse).collect(Collectors.toList());
}
```

**Preserving existing behavior:**
- The existing `GET /api/v1/time-entries?entryDate=...` without status param must continue to return all entries.
- The `TimeEntryRequest` DTO and `POST` endpoint are unchanged.
- The `rejectionReason` field on the entity is not needed for this story (it's used in Epic 3's resubmission flow).

**Important ownership check:**
Use 404 (ResourceNotFoundException) instead of 403 when the entry doesn't belong to the current user. This prevents information leakage — an attacker cannot probe whether an entry ID belongs to another user.

### Android Changes

**New files:**
1. `TimeEntryUpdateRequest.kt` — data class with optional `durationMinutes: Int?` and `note: String?`

**Files to modify:**
1. `ApiService.kt` — add `@PUT("api/v1/time-entries/{id}") updateTimeEntry`
2. `TimeEntryRepository.kt` — add `updateTimeEntry()` method
3. `TimeEntryViewModel.kt` — add `editingEntryId`, `startEdit()`, `cancelEdit()`, `updateEntry()`
4. `TimeEntryScreen.kt` — add Edit button to EntryCard, edit form, approved banner
5. `TimeEntryViewModelTest.kt` — add edit-related tests
6. `FakeApiService.kt` — implement `updateTimeEntry()`

**Edit flow in TimeEntryViewModel:**
```kotlin
fun startEdit(entryId: Long) {
    val entry = _uiState.value.todayEntries.find { it.id == entryId } ?: return
    _uiState.value = _uiState.value.copy(
        editingEntryId = entryId,
        selectedProjectId = entry.projectId,
        hours = (entry.durationMinutes / 60.0).let { 
            if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString() 
        },
        note = entry.note ?: ""
    )
}

fun cancelEdit() {
    _uiState.value = _uiState.value.copy(
        editingEntryId = null,
        selectedProjectId = null,
        hours = "",
        note = ""
    )
}

fun updateEntry() {
    val state = _uiState.value
    val entryId = state.editingEntryId ?: return
    val hours = state.hours.toDoubleOrNull() ?: 0.0
    if (hours <= 0) {
        _events.trySend(TimeEntryEvent.ShowSnackbar("Please enter hours greater than 0"))
        return
    }
    val durationMinutes = (hours * 60).roundToInt()
    
    _uiState.value = _uiState.value.copy(isSubmitting = true)
    viewModelScope.launch {
        val result = timeEntryRepository.updateTimeEntry(
            entryId = entryId,
            durationMinutes = durationMinutes,
            note = state.note.ifBlank { null }
        )
        result.fold(
            onSuccess = {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    editingEntryId = null,
                    selectedProjectId = null,
                    hours = "",
                    note = ""
                )
                _events.trySend(TimeEntryEvent.ShowSnackbar("Updated! ✅"))
                refresh()
            },
            onFailure = { error ->
                _uiState.value = _uiState.value.copy(isSubmitting = false)
                _events.trySend(TimeEntryEvent.ShowSnackbar(
                    error.message ?: "Connection lost. Your data is safe."
                ))
            }
        )
    }
}
```

**EntryCard changes:**
The existing `EntryCard` already shows project name, hours, note, and status chip. Add:
- For PENDING/REJECTED: show "Edit" `OutlinedButton` at the bottom of the card
- For APPROVED: show a `Surface` banner "Approved — cannot be modified" with amber/background color

**Edit form:**
Reuse the existing `TimeEntryForm` composable. The `submitEntry()` method already handles the create flow. The edit flow uses `updateEntry()` instead. The screen logic:
```kotlin
when {
    uiState.editingEntryId != null -> {
        // Show edit form (reuses TimeEntryForm or a variant with Save/Cancel)
    }
    uiState.selectedProjectId != null -> {
        // Existing create flow
    }
    else -> {
        // Project selection
    }
}
```

**Restricting the flow:**
When `editingEntryId != null`, the `selectedProjectId` is set by `startEdit()` and the user sees the same TimeEntryForm but with "Save" instead of "Submit" and a "Cancel" button. This reuses existing layout code while keeping the create and edit flows separate in the ViewModel.

### What Does NOT Change

- **No Flyway migrations** — the `time_entries` table already has all required columns
- **No TimeEntry entity changes** — all fields already exist
- **No TimeEntryRequest changes** — POST create flow is untouched
- **No TimeEntryResponse changes** — all fields needed by Android already exposed
- **No existing GET behavior breaks** — status param is optional, defaults to existing behavior
- **No project member validation needed** — editing doesn't change project assignment
- **No DTO changes for the create flow** — create and update use separate DTOs

### Cross-Story Dependencies

- **Story 2.2a (complete):** Created time_entries table, basic CRUD infrastructure
- **Story 2.2b (complete):** Removed duplicate-check enabling split-time, added DatePicker
- **Story 3.1 (future):** PM approval flow — changes entry status to APPROVED/REJECTED, which this story's lock logic depends on
- **Story 3.2 (future):** Resubmission of rejected entries — this story preserves REJECTED status but doesn't change it to PENDING (that's resubmission)

### Testing Requirements

**Server test scenarios in `TimeEntryServiceTest.java`:**
- Create sample entry, mock `findById()`, verify update works for PENDING
- Create APPROVED entry, verify ConflictException
- Create REJECTED entry, verify update succeeds but status stays REJECTED
- Create entry owned by different user, verify 404
- Mock `findById()` returning empty, verify 404
- Mock `findByUserIdAndEntryDateAndStatusOrderByCreatedAtAsc`, verify filtering

Note: Mockito strict stubbing applies. When using `@ExtendWith(MockitoExtension.class)`:
- Any unused `when()` will cause a failure
- Use `lenient()` for mocks that may not be called in every test path, or structure tests so only relevant mocks are set up

**Android test scenarios in `TimeEntryViewModelTest.kt`:**
- `startEdit_shouldSetEditingEntryId` — calls startEdit with an entry ID from todayEntries, verifies editingEntryId
- `cancelEdit_shouldClearEditingEntryId` — starts edit then cancels, verifies clearing
- `updateEntry_shouldSucceed` — starts edit, sets hours, calls updateEntry, verifies ShowSnackbar event
- `updateEntry_onError_shouldShowError` — sets shouldFail, verifies error event

**FakeApiService.updateTimeEntry implementation:**
```kotlin
override suspend fun updateTimeEntry(id: Long, request: TimeEntryUpdateRequest): Response<TimeEntryResponse> {
    return if (shouldFail) {
        Response.error(500, ResponseBody.create(null, "{}"))
    } else {
        val index = timeEntries.indexOfFirst { it.id == id }
        if (index >= 0) {
            val entry = timeEntries[index]
            val updated = entry.copy(
                durationMinutes = request.durationMinutes ?: entry.durationMinutes,
                note = request.note ?: entry.note
            )
            timeEntries[index] = updated
            Response.success(updated)
        } else {
            Response.error(404, ResponseBody.create(null, "{}"))
        }
    }
}
```

## References

- **Epic context:** [Source: epics.md#Story-2.2c-Time-Entry-Management] — Original ACs for edit and approval lock
- **Architecture:** [Source: architecture.md#Implementation-Patterns] — Controller/Service/Repository layering, error handling
- **UX Journey 1:** [Source: ux-design-specification.md#Journey-1] — Team Member time entry flow
- **UX-DR9:** [Source: ux-design-specification.md#Empty---Loading-States] — Entry state display patterns
- **UX-DR8:** [Source: ux-design-specification.md#Feedback-Patterns] — Success/Error snackbar feedback patterns
- **Server (current state):** [Source: TimeEntryService.java] — Existing create() and getEntriesByDate()
- **Server test (current state):** [Source: TimeEntryServiceTest.java] — Existing test structure
- **Android ViewModel:** [Source: TimeEntryViewModel.kt] — Current state management
- **Android Screen:** [Source: TimeEntryScreen.kt] — Current screen with EntryCard and TimeEntryForm
- **Android Repository:** [Source: TimeEntryRepository.kt] — Current repository pattern
- **FakeApiService:** [Source: FakeApiService.kt] — Test fake with timeEntries list
- **Story 2.2a:** [Source: 2-2a-basic-time-entry.md] — Flyway V4, base time entry patterns
- **Story 2.2b:** [Source: 2-2b-advanced-time-entry-back-entry-split-time.md] — DatePicker, Done button patterns

## Dev Agent Record

### Agent Model Used

DeepSeek-V4-Flash (via Claude Code)

### Debug Log References

### Completion Notes List

- ✅ Task 1: Created TimeEntryUpdateRequest.java with Jakarta validation
- ✅ Task 2: Added optional status filter to GET /api/v1/time-entries (server)
- ✅ Task 3: Added update() method to TimeEntryService with ownership check and APPROVED lock
- ✅ Task 4: Added PUT /api/v1/time-entries/{id} endpoint to controller
- ✅ Task 5: Added 6 server test scenarios (all pass, 0 regressions)
- ✅ Task 6: Created TimeEntryUpdateRequest.kt, added PUT to ApiService and TimeEntryRepository
- ✅ Task 7: Added editingEntryId, startEdit(), cancelEdit(), updateEntry() to ViewModel
- ✅ Task 8: Added Edit button (PENDING/REJECTED) and approved banner (APPROVED) to EntryCard
- ✅ Task 9: Added edit form with Save/Cancel in TimeEntryScreen
- ✅ Task 10: Added updateTimeEntry to FakeApiService and 4 ViewModel tests
- ✅ Task 11: Server test suite passes (BUILD SUCCESSFUL)

### File List

- `pwt-server/src/main/java/com/qizhi/pwt/timeentry/dto/TimeEntryUpdateRequest.java` (NEW)
- `pwt-server/src/main/java/com/qizhi/pwt/timeentry/TimeEntryRepository.java` (MODIFIED)
- `pwt-server/src/main/java/com/qizhi/pwt/timeentry/TimeEntryService.java` (MODIFIED)
- `pwt-server/src/main/java/com/qizhi/pwt/timeentry/TimeEntryController.java` (MODIFIED)
- `pwt-server/src/test/java/com/qizhi/pwt/timeentry/TimeEntryServiceTest.java` (MODIFIED)
- `pwt-server/src/test/java/com/qizhi/pwt/timeentry/TimeEntryControllerTest.java` (MODIFIED)
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/dto/TimeEntryUpdateRequest.kt` (NEW)
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/remote/ApiService.kt` (MODIFIED)
- `pwt-android/app/src/main/java/com/qizhi/pwt/data/repository/TimeEntryRepository.kt` (MODIFIED)
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/entry/TimeEntryViewModel.kt` (MODIFIED)
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/entry/TimeEntryScreen.kt` (MODIFIED)
- `pwt-android/app/src/test/java/com/qizhi/pwt/shared/FakeApiService.kt` (MODIFIED)
- `pwt-android/app/src/test/java/com/qizhi/pwt/ui/entry/TimeEntryViewModelTest.kt` (MODIFIED)