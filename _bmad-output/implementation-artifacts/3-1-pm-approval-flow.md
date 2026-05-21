# Story 3.1: PM Approval Flow

Status: done

## Story

As a Project Manager,
I want to view pending time entries grouped by team member and approve or reject them with comments,
So that I can efficiently close the week with accurate, verified time data.

## Acceptance Criteria

### Backend — Pending Entries & Approval/Rejection
1. **Given** an authenticated PM, **When** they call `GET /api/v1/projects/managed/entries/pending`, **Then** the API returns 200 with pending entries grouped by team member, each entry showing: team member name, project name, date, duration_minutes, note, submission_timestamp.
2. **Given** an authenticated PM, **When** they call `POST /api/v1/time-entries/{id}/approve`, **Then** the entry status changes to APPROVED and returns 200, and an approval audit record is created with PM id and timestamp.
3. **Given** an authenticated PM, **When** they call `POST /api/v1/time-entries/{id}/reject` with a non-empty comment, **Then** the entry status changes to REJECTED and returns 200, and a rejection audit record is created with PM id, comment, and timestamp.
4. **Given** a PM tries to reject without a comment, **When** they call `POST /api/v1/time-entries/{id}/reject` with empty comment, **Then** the server returns 400 "Rejection comment is required".
5. **Given** a non-PM user, **When** they call approve/reject endpoints, **Then** the server returns 403 Forbidden.
6. **Given** a PM tries to approve an already-approved entry, **When** they call approve, **Then** the server returns 409 "Entry was already approved by another user".

### Android — Approval List Screen
7. **Given** a PM opens the Android approval screen, **When** the screen loads, **Then** pending entries are displayed grouped by team member with section headers, each shown as an Approval Card with amber left-border status bar.
8. **Given** the PM views an Approval Card, **Then** it shows: member name, project name, hours, date, note, and two action buttons (Approve / Reject).
9. **Given** the PM taps "Approve", **Then** the card updates show status as "Approved" with green left-border and a success snackbar appears.
10. **Given** the PM taps "Reject", **Then** a rejection dialog opens with a comment text field and "Submit" button disabled until comment is non-empty.
11. **Given** two PMs open the same pending entry simultaneously, **When** both approve, **Then** only the first succeeds; the second gets a snackbar "This entry was already approved".
12. **Given** the approval list screen, **When** the user swipes down, **Then** pull-to-refresh re-fetches the pending entries list.

## Tasks / Subtasks

### Backend
- [x] Task 1: Approval model & migration (AC: 2-3)
  - [x] Create `Approval` JPA entity with fields: id, time_entry_id, action (APPROVE/REJECT/OVERRIDE), actor_id, comment, created_at
  - [x] Create Flyway V4 migration `V4__create_approvals.sql`
  - [x] Create `ApprovalRepository` with Spring Data JPA
- [x] Task 2: Pending entries endpoint (AC: 1, 5)
  - [x] Create `PendingEntryResponse` DTO (id, projectName, entryDate, durationMinutes, note, status)
  - [x] Create `PendingEntryGroup` DTO (userId, userDisplayName, entries)
  - [x] Add `getManagedProjectIds()` and `getPendingEntries()` to `ApprovalService`
  - [x] Add `GET /api/v1/projects/managed/entries/pending` to `ApprovalController` with `@PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")`
  - [x] Add test: `ApprovalServiceTest.testGetPendingEntries`
- [x] Task 3: Approve endpoint (AC: 2, 5-6)
  - [x] Add `approveEntry(Long entryId, Long pmUserId)` to `ApprovalService` — validates PENDING status, sets APPROVED, creates audit record
  - [x] Add `POST /api/v1/time-entries/{id}/approve` to `ApprovalController`
  - [x] Guard: entry must be in PENDING status (409 if already approved)
  - [x] Add test: `ApprovalServiceTest.testApproveEntry`
- [x] Task 4: Reject endpoint (AC: 3-5)
  - [x] Create `RejectRequest` DTO (comment)
  - [x] Add `rejectEntry(Long entryId, Long pmUserId, String comment)` to `ApprovalService` — validates PENDING status, sets REJECTED with rejection_reason, creates audit record
  - [x] Add `POST /api/v1/time-entries/{id}/reject` to `ApprovalController`
  - [x] Guard: rejection comment must be non-empty (400)
  - [x] Add test: `ApprovalServiceTest.testRejectEntry`

### Android
- [x] Task 5: Approval list screen (AC: 7-9, 12)
  - [x] Create `ApprovalViewModel` (HiltViewModel, StateFlow for UI state, Channel for events)
  - [x] Create `ApprovalListScreen` composable with:
    - TopAppBar with back navigation
    - PullToRefreshBox for swipe-to-refresh
    - GroupSection composable (team member headers + entries)
    - ApprovalCard composable (left-border status bar, project/date/hours/note, Approve/Reject buttons)
    - Error state with retry button
    - Empty state "All caught up!"
    - Loading indicator
  - [x] Add route to `MainActivity.kt`
- [x] Task 6: Rejection dialog (AC: 10-11)
  - [x] Create `RejectionDialog` composable with comment field
  - [x] "Submit" button disabled until comment is non-empty
  - [x] Handle 409 conflict with snackbar "Entry was already approved by another user"

## Dev Notes

### Architecture & Patterns

- **Approval audit**: The `Approval` entity records every action (APPROVE/REJECT) with actor, timestamp, and optional comment. This provides a complete audit trail independent of the time entry status.
- **PM identification**: PMs are identified by project assignment (pm_user_id on `projects` table), not just role. The service fetches managed project IDs, then queries time entries for those projects.
- **Grouping**: Pending entries are grouped by user ID on the server side using `PendingEntryGroup`. The Android UI renders these as sections with team member header text.
- **409 Conflict pattern**: Optimistic concurrency — first writer wins, second gets 409. The Android client detects this via the error message and shows a contextual snackbar.

### Files Modified

**Backend:**
- `pwt-server/src/main/java/com/qizhi/pwt/approval/ApprovalController.java` — pending entries, approve, reject endpoints
- `pwt-server/src/main/java/com/qizhi/pwt/approval/ApprovalService.java` — getPendingEntries, approveEntry, rejectEntry
- `pwt-server/src/main/java/com/qizhi/pwt/approval/ApprovalRepository.java` — Spring Data JPA
- `pwt-server/src/main/java/com/qizhi/pwt/approval/model/Approval.java` — JPA entity
- `pwt-server/src/main/java/com/qizhi/pwt/approval/dto/PendingEntryGroup.java` — group DTO
- `pwt-server/src/main/java/com/qizhi/pwt/approval/dto/PendingEntryResponse.java` — entry DTO
- `pwt-server/src/main/java/com/qizhi/pwt/approval/dto/RejectRequest.java` — request DTO
- `pwt-server/src/main/resources/db/migration/V4__create_approvals.sql` — Flyway migration
- `pwt-server/src/test/java/com/qizhi/pwt/approval/ApprovalServiceTest.java`
- `pwt-server/src/test/java/com/qizhi/pwt/approval/ApprovalControllerTest.java`

**Android:**
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/approval/ApprovalViewModel.kt`
- `pwt-android/app/src/main/java/com/qizhi/pwt/ui/approval/ApprovalListScreen.kt`

### Testing Standards

- **Backend**: JUnit 5 + Mockito, MockMvc standaloneSetup with setSecurityContext() pattern
- **Android**: ViewModel unit tests via JUnit, UI tests via Compose UI Test framework

### References

- [Source: epics.md#Story-3.1] All ACs, FR coverage (FR12, FR13, FR14)
- [Source: architecture.md] API patterns, approval package structure, RBAC enforcement
- [Source: ux-design-specification.md] Approval Card (UX-DR1), feedback patterns (UX-DR8), pull-to-refresh (UX-DR12)
- [Source: epics.md#Epic-3] Implementation notes for approval UI

## Dev Agent Record

### Agent Model Used

DeepSeek-V4-Flash (via Claude Code)

### Debug Log References

- Backend: All tests pass (BUILD SUCCESSFUL)
- Android: Code complete

### Completion Notes List

- Backend: Approval model + migration, pending entries endpoint (grouped by team member), approve/reject endpoints with audit trail, 409 conflict handling, RBAC enforcement via @PreAuthorize
- Android: ApprovalListScreen with PullToRefreshBox, ApprovalCard with left-border status colors, GroupSection headers, RejectionDialog with comment validation, EntryOverridden event handling

### File List

**Backend:**
- pwt-server/src/main/java/com/qizhi/pwt/approval/ApprovalController.java
- pwt-server/src/main/java/com/qizhi/pwt/approval/ApprovalService.java
- pwt-server/src/main/java/com/qizhi/pwt/approval/ApprovalRepository.java
- pwt-server/src/main/java/com/qizhi/pwt/approval/model/Approval.java
- pwt-server/src/main/java/com/qizhi/pwt/approval/dto/PendingEntryGroup.java
- pwt-server/src/main/java/com/qizhi/pwt/approval/dto/PendingEntryResponse.java
- pwt-server/src/main/java/com/qizhi/pwt/approval/dto/RejectRequest.java
- pwt-server/src/main/resources/db/migration/V4__create_approvals.sql
- pwt-server/src/test/java/com/qizhi/pwt/approval/ApprovalServiceTest.java
- pwt-server/src/test/java/com/qizhi/pwt/approval/ApprovalControllerTest.java

**Android:**
- pwt-android/app/src/main/java/com/qizhi/pwt/ui/approval/ApprovalViewModel.kt
- pwt-android/app/src/main/java/com/qizhi/pwt/ui/approval/ApprovalListScreen.kt
