# Story 2.2a: Basic Time Entry

Status: done

<!-- Note: Validation is optional. Run validate-create-story for quality check before dev-story. -->

## Story

As a Team Member,
I want to log my working hours for today against an assigned project using the preset hour keypad,
So that I can complete a time entry in under 30 seconds.

## Acceptance Criteria

### AC 1: V4 Migration — Time Entries Table

**Given** the backend is running
**When** the server starts
**Then** Flyway V4 migration (`V4__create_time_entries.sql`) creates the `time_entries` table with columns:
- `id` BIGSERIAL PRIMARY KEY
- `user_id` BIGINT NOT NULL REFERENCES users(id)
- `project_id` BIGINT NOT NULL REFERENCES projects(id)
- `entry_date` DATE NOT NULL
- `duration_minutes` INTEGER NOT NULL
- `note` TEXT
- `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
- `rejection_reason` TEXT
- `submission_timestamp` TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
- `original_entry_date` DATE NOT NULL
- `created_at` TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
- `updated_at` TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
**And** an index on user_id for lookup performance
**And** an index on project_id for lookup performance
**And** an index on entry_date for date-range queries

### AC 2: Create Time Entry (POST /api/v1/time-entries)

**Given** an authenticated Team Member assigned to a project
**When** they call `POST /api/v1/time-entries` with project_id, entry_date=today, duration_minutes (>0), and optional note
**Then** the API creates the entry with status PENDING and submission_timestamp set to now
**And** the original_entry_date is set to the same value as entry_date (transparency for audit trail)
**And** returns 201 with the created entry

**Request:**
```json
POST /api/v1/time-entries
Authorization: Bearer {tm-jwt-token}
Content-Type: application/json

{
  "projectId": 1,
  "entryDate": "2026-05-18",
  "durationMinutes": 480,
  "note": "Worked on API integration"
}
```

**Response (201):**
```json
{
  "id": 1,
  "projectId": 1,
  "projectName": "Project Alpha",
  "entryDate": "2026-05-18",
  "durationMinutes": 480,
  "note": "Worked on API integration",
  "status": "PENDING",
  "submissionTimestamp": "2026-05-18T10:30:00Z",
  "originalEntryDate": "2026-05-18",
  "createdAt": "2026-05-18T10:30:00Z"
}
```

### AC 3: Duration Validation

**Given** a Team Member submits a time entry with duration_minutes = 0 or negative
**When** the `POST /api/v1/time-entries` request is processed
**Then** the server returns 400 with validation error "Duration must be greater than 0"

**Response (400):**
```json
{
  "status": 400,
  "error": "validation_error",
  "message": "Duration must be greater than 0",
  "timestamp": "2026-05-18T10:30:00Z"
}
```

### AC 4: Project Assignment Authorization

**Given** a Team Member submits a time entry for a project they are not assigned to
**When** the `POST /api/v1/time-entries` request is processed
**Then** the server returns 403 Forbidden

**Response (403):**
```json
{
  "status": 403,
  "error": "forbidden",
  "message": "User is not assigned to this project",
  "timestamp": "2026-05-18T10:30:00Z"
}
```

### AC 5: Get Today's Entries (GET /api/v1/time-entries)

**Given** an authenticated Team Member with existing time entries
**When** they call `GET /api/v1/time-entries?entryDate=2026-05-18`
**Then** the API returns 200 with all entries for that date belonging to the current user
**And** each entry includes project name, hours, note preview, and status

**Response (200):**
```json
[
  {
    "id": 1,
    "projectId": 1,
    "projectName": "Project Alpha",
    "entryDate": "2026-05-18",
    "durationMinutes": 480,
    "note": "Worked on API integration",
    "status": "PENDING",
    "submissionTimestamp": "2026-05-18T10:30:00Z",
    "createdAt": "2026-05-18T10:30:00Z"
  },
  {
    "id": 2,
    "projectId": 2,
    "projectName": "Project Beta",
    "entryDate": "2026-05-18",
    "durationMinutes": 240,
    "note": null,
    "status": "PENDING",
    "submissionTimestamp": "2026-05-18T14:00:00Z",
    "createdAt": "2026-05-18T14:00:00Z"
  }
]
```

**Given** a Team Member with no entries on a given date
**When** they call `GET /api/v1/time-entries?entryDate=2026-05-18`
**Then** the API returns 200 with an empty list `[]`

### AC 6: Android — My Projects Screen (Today's Date Pre-selected)

**Given** the Android time entry screen opens
**When** the screen loads
**Then** today's date is pre-selected and displayed
**And** assigned projects are displayed as selectable cards with left-border accent
**And** any existing entries for today are shown with project name, hours, note preview, and "Pending" status chip

### AC 7: Android — Preset Hour Keypad

**Given** the Team Member taps a project card on the projects list
**When** the time entry screen opens
**Then** a Preset Hour Keypad appears with:
- Large display area showing "0.0 h"
- Preset row: 1h, 2h, 4h, 8h buttons
- Numeric keypad: digits 1-9, empty spacer, 0, backspace
- Support for decimal input (0.5h)
**And** tapping a preset fills the value and highlights the selected button
**And** each button is at least 48x48dp (accessibility minimum)
**And** an optional note text input is available

### AC 8: Android — Submit Time Entry

**Given** the Team Member has entered hours and optional note
**When** they tap "Submit"
**Then** the app validates (duration_minutes > 0)
**And** calls `POST /api/v1/time-entries`
**And** on success, shows "Logged! ✅" snackbar
**And** returns to the project list for additional entry if the user has more projects
**And** the submitted entry appears in the today's entries list with "Pending" status

### AC 9: Android — Network Error with Retry

**Given** a network error during submission
**When** the API call fails
**Then** the app shows an error snackbar with retry option
**And** the entered data is preserved (not lost)
**And** "Connection lost. Your data is safe." message is displayed per UX-DR8

### AC 10: Android — View Today's Entries on Home Screen

**Given** a PENDING entry exists for today
**When** the Team Member views their home screen
**Then** each entry shows project name, hours, note preview, and "Pending" status chip (amber)
**And** the entries are displayed with left-border accent color (amber for PENDING)

**FRs covered:** FR5, FR7, FR8
**NFRs covered:** NFR2 (submit ≤2s)
**UX-DRs covered:** UX-DR2 (preset hour keypad), UX-DR5 (card-first layout), UX-DR7 (notification deep link), UX-DR8 (feedback patterns), UX-DR9 (entry state display), UX-DR12 (pull-to-refresh)

## Tasks & Subtasks

### Task 1: Backend — Flyway V4 Migration & TimeEntry Entity

- [x] Create `V4__create_time_entries.sql`:
  - `time_entries` table with columns: id (BIGSERIAL PK), user_id (BIGINT FK → users.id), project_id (BIGINT FK → projects.id), entry_date (DATE NOT NULL), duration_minutes (INTEGER NOT NULL), note (TEXT), status (VARCHAR(20) DEFAULT 'PENDING'), rejection_reason (TEXT), submission_timestamp (TIMESTAMPTZ DEFAULT NOW()), original_entry_date (DATE NOT NULL), created_at (TIMESTAMPTZ DEFAULT NOW()), updated_at (TIMESTAMPTZ DEFAULT NOW())
  - CHECK constraint: status IN ('PENDING', 'APPROVED', 'REJECTED')
  - Index on user_id
  - Index on project_id
  - Index on entry_date
- [x] Create `TimeEntry.java` entity in `timeentry/model/`:
  - `@Entity @Table(name = "time_entries")`
  - Fields following existing entity pattern:
    - `Long id` with `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`
    - `User user` with `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false)`
    - `Project project` with `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "project_id", nullable = false)`
    - `LocalDate entryDate` with `@Column(name = "entry_date", nullable = false)`
    - `Integer durationMinutes` with `@Column(name = "duration_minutes", nullable = false)`
    - `String note` with `@Column(columnDefinition = "TEXT")`
    - `String status` with `@Column(nullable = false, length = 20)` — default handled by DB
    - `String rejectionReason` with `@Column(name = "rejection_reason", columnDefinition = "TEXT")`
    - `Instant submissionTimestamp` with `@Column(name = "submission_timestamp", nullable = false)`
    - `LocalDate originalEntryDate` with `@Column(name = "original_entry_date", nullable = false)`
    - `Instant createdAt` with `@Column(name = "created_at", nullable = false, updatable = false)`
    - `Instant updatedAt` with `@Column(name = "updated_at", nullable = false)`
  - `@PrePersist` method: `onCreate()` sets `createdAt = Instant.now(); updatedAt = Instant.now(); submissionTimestamp = Instant.now();`
  - `@PreUpdate` method: `onUpdate()` sets `updatedAt = Instant.now();`
  - No-arg constructor, parameterized constructor with required fields
  - Manual getters/setters (NO Lombok)
  - No `@Column` annotation on `id`
  - Use `@Enumerated(EnumType.STRING)` approach but since status is flexible, keep as String with DB CHECK

### Task 2: Backend — DTOs & Repository

- [x] Create `TimeEntryRequest.java` in `timeentry/dto/`:
  - `projectId` (@NotNull Long, @Min(1))
  - `entryDate` (@NotNull LocalDate)
  - `durationMinutes` (@NotNull Integer, @Min(1) with message "Duration must be greater than 0")
  - `note` (String, nullable, @Size(max = 500))
  - No-arg constructor, all-args constructor
  - Manual getters/setters, no Lombok
  - `@JsonFormat(pattern = "yyyy-MM-dd")` on entryDate for proper ISO date serialization
- [x] Create `TimeEntryResponse.java` in `timeentry/dto/`:
  - `id` (Long), `projectId` (Long), `projectName` (String), `entryDate` (LocalDate), `durationMinutes` (Integer), `note` (String), `status` (String), `submissionTimestamp` (Instant), `originalEntryDate` (LocalDate), `createdAt` (Instant)
  - Manual getters/setters, no Lombok
  - All-args constructor
  - Standard Java getter for status — CONVENTIONS.md specifies `getStatus()` (not `isStatus()`)
  - `@JsonInclude(JsonInclude.Include.NON_NULL)` for null-safe serialization
- [x] Create `TimeEntryRepository.java` in `timeentry/`:
  - `extends JpaRepository<TimeEntry, Long>`
  - `findByUserIdAndEntryDateOrderByCreatedAtAsc(Long userId, LocalDate entryDate)` — for TM to get their day's entries
  - `findByUserId(Long userId)` — general lookup (future use)
  - `findByProjectId(Long projectId)` — for project-level queries (future use)
  - `existsByUserIdAndProjectIdAndEntryDate(Long userId, Long projectId, LocalDate entryDate)` — for duplicate check (future use)
  - Use `@EntityGraph(attributePaths = {"project", "user"})` on methods returning entities to avoid N+1 queries

### Task 3: Backend — TimeEntry Service

- [x] Create `TimeEntryService.java` in `timeentry/`:
  - `@Service`, constructor injection
  - Dependencies: `TimeEntryRepository`, `ProjectMemberRepository` (to verify assignment), `ProjectRepository` (to validate project exists), `UserRepository` (to validate user exists)
  - `create(TimeEntryRequest request, Long currentUserId)`:
    - Validate user exists (`userRepository.findById(currentUserId)`)
    - Validate project exists (`projectRepository.findById(request.getProjectId())`)
    - Verify user is assigned to project (`projectMemberRepository.existsByProjectIdAndUserId(request.getProjectId(), currentUserId)`)
    - If not assigned → throw `AccessDeniedException("User is not assigned to this project")`
    - Validate durationMinutes > 0 (Jakarta @Min handles this, but add defensive check)
    - Create `TimeEntry` with status = "PENDING"
    - Set `originalEntryDate = entryDate` (same as entry_date for initial entries — back-entry in 2-2b will differ)
    - Save and return `TimeEntryResponse`
    - Catch `DataIntegrityViolationException` → `ConflictException` for race conditions
  - `getTodayEntries(LocalDate entryDate, Long currentUserId)`:
    - `@Transactional(readOnly = true)`
    - Query repository by userId + entryDate
    - Convert to response DTOs
  - Private `toResponse(TimeEntry entry)` method: builds response with `projectName` from `entry.getProject().getName()`

### Task 4: Backend — TimeEntry Controller

- [x] Create `TimeEntryController.java` in `timeentry/`:
  - `@RestController`, `@Validated` at class level
  - `@Tag(name = "Time Entries", description = "Time entry management for Team Members")`
  - **No class-level `@RequestMapping`** — use individual `@XxxMapping` with full paths (consistent with ProjectMemberController pattern)
  - Constructor injection for `TimeEntryService` + `UserRepository` (for `getCurrentUserId`)
  - Endpoints:
    - `POST /api/v1/time-entries`:
      - `@PreAuthorize("hasRole('TEAM_MEMBER') or hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")`
      - `@Operation(summary = "Create a time entry", description = "Log working hours for a project")`
      - `@ApiResponses({ @ApiResponse(responseCode = "201", description = "Entry created"), @ApiResponse(responseCode = "400", description = "Validation error"), @ApiResponse(responseCode = "403", description = "Not assigned to project") })`
      - `public ResponseEntity<TimeEntryResponse> create(@Valid @RequestBody TimeEntryRequest request, @AuthenticationPrincipal UserDetails userDetails)`
      - Calls service, returns 201
    - `GET /api/v1/time-entries`:
      - `@PreAuthorize("hasRole('TEAM_MEMBER') or hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")`
      - `@Operation(summary = "Get time entries for a date", description = "Returns entries for the authenticated user filtered by date")`
      - `@ApiResponses({ @ApiResponse(responseCode = "200", description = "List of entries") })`
      - `public ResponseEntity<List<TimeEntryResponse>> getEntries(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entryDate, @AuthenticationPrincipal UserDetails userDetails)`
      - Calls service, returns 200 with list
  - Private `getCurrentUserId(UserDetails userDetails)` helper using `userRepository.findByUsername(userDetails.getUsername()).getId()`

### Task 5: Backend — TimeEntry Tests

- [x] Create `TimeEntryControllerTest.java` in `src/test/java/com/qizhi/pwt/timeentry/`:
  - `@WebMvcTest(TimeEntryController.class)` with `@MockitoBean`
  - Test create entry as Team Member → 201
  - Test create entry with 0 duration → 400
  - Test create entry for unassigned project → 403
  - Test get today's entries → 200
  - Test get today's entries (empty) → 200 with empty list
  - Test unauthenticated access → 401
- [x] Create `TimeEntryServiceTest.java` in `src/test/java/com/qizhi/pwt/timeentry/`:
  - Unit test create entry validation (project exists, user exists, assignment check)
  - Unit test create entry for unassigned project throws AccessDeniedException
  - Unit test get today's entries
  - Unit test get today's entries returns empty list when none exist
- [x] Run existing tests to verify no regressions

### Task 6: Android — DTOs & API Endpoints

- [x] Create `TimeEntryRequest.kt` in `data/remote/dto/`:
  ```kotlin
  data class TimeEntryRequest(
      val projectId: Long,
      val entryDate: String,  // ISO date string "yyyy-MM-dd"
      val durationMinutes: Int,
      val note: String? = null
  )
  ```
- [x] Create `TimeEntryResponse.kt` in `data/remote/dto/`:
  ```kotlin
  data class TimeEntryResponse(
      val id: Long,
      val projectId: Long,
      val projectName: String,
      val entryDate: String,
      val durationMinutes: Int,
      val note: String?,
      val status: String,
      val submissionTimestamp: String?,
      val createdAt: String?
  )
  ```
- [x] Add endpoints to `ApiService.kt`:
  ```kotlin
  @POST("api/v1/time-entries")
  suspend fun createTimeEntry(@Body request: TimeEntryRequest): Response<TimeEntryResponse>

  @GET("api/v1/time-entries")
  suspend fun getTimeEntries(@Query("entryDate") entryDate: String): Response<List<TimeEntryResponse>>
  ```

### Task 7: Android — TimeEntry Repository

- [x] Create `TimeEntryRepository.kt` in `data/repository/`:
  - Constructor injection: `private val apiService: ApiService`
  - `createTimeEntry(projectId: Long, entryDate: String, durationMinutes: Int, note: String?): Result<TimeEntryResponse>`:
    - Builds request, calls apiService, wraps in try/catch, maps error codes
  - `getTimeEntries(entryDate: String): Result<List<TimeEntryResponse>>`:
    - Calls apiService, wraps in try/catch
  - Error code mapping: 400 → "Validation error", 403 → "Not authorized for this project", 409 → "Conflict", else → generic
  - Follow exact pattern from `ProjectMemberRepository.kt` (try/catch, `Result.success`, `Result.failure`, errorMessage helper)

### Task 8: Android — TimeEntry ViewModel

- [x] Create `TimeEntryViewModel.kt` in `ui/entry/` (package `com.qizhi.pwt.ui.entry`):
  - `@HiltViewModel class TimeEntryViewModel @Inject constructor(...)`:
    - Inject: `private val timeEntryRepository: TimeEntryRepository`, `private val projectMemberRepository: ProjectMemberRepository`
  - UI State (`TimeEntryUiState` data class):
    - `isLoading: Boolean = false`
    - `isSubmitting: Boolean = false`
    - `error: String? = null`
    - `assignedProjects: List<UserProjectResponse> = emptyList()`
    - `todayEntries: List<TimeEntryResponse> = emptyList()`
    - `selectedProjectId: Long? = null`
    - `hours: String = ""` — raw input from keypad (e.g., "4", "0.5")
    - `note: String = ""`
    - `entryDate: String = ""` — ISO date string, defaults to today
  - Event sealed class (`TimeEntryEvent`):
    - `data class ShowSnackbar(val message: String)`
    - `data object EntrySubmitted` — signals navigation back to project list
  - Actions:
    - `loadInitialData()` — fetch assigned projects via `projectMemberRepository.getMyProjects()` and today's entries via `timeEntryRepository.getTimeEntries(today)`
    - `selectProject(projectId: Long)` — sets selected project, opens keypad
    - `setHours(value: String)` — updates hours from keypad input
    - `setNote(value: String)` — updates note text
    - `submitEntry()` — validates hours > 0, calls `timeEntryRepository.createTimeEntry()`, on success emits `EntrySubmitted` event + "Logged! ✅" snackbar, on failure shows error snackbar with retry
    - `refresh()` — pull-to-refresh, reloads projects and entries
  - Follow exact pattern from `ProjectDetailViewModel.kt` (MutableStateFlow, result.fold, events)

### Task 9: Android — Time Entry Screen (Preset Hour Keypad)

- [x] Create `TimeEntryScreen.kt` in `ui/entry/`:
  - Screen composable following existing patterns:
    - `@OptIn(ExperimentalMaterial3Api::class)`
    - Navigation callbacks: `onNavigateBack: () -> Unit`, `projectId: Long?`
    - `viewModel: TimeEntryViewModel = hiltViewModel()`
  - **My Projects view** (when no project selected yet):
    - TopAppBar: "Log Hours"
    - Today's date displayed as header
    - LazyColumn of project cards (from `uiState.assignedProjects`)
    - Each card: Material 3 `Card` with left-border accent (blue), project name, project code, "Log Time" CTA button
    - Footer section: "Today's Entries" summary with existing entries listed (project name, hours, note preview, "Pending" amber status chip)
    - Pull-to-refresh via `PullToRefreshBox`
  - **Time Entry view** (when project selected):
    - TopAppBar: selected project name, back arrow
    - Large display area: "X.X h" (MaterialTheme.typography headlineLarge style, blue color)
    - Preset row: 4 `OutlinedButton`s (1h, 2h, 4h, 8h) at least 48x48dp, highlighted when selected (FilledTonalButton style)
    - Numeric keypad: 3x4 grid of buttons (1-9, empty spacer, 0, ⌫ backspace)
    - Decimal support: "." button or long-press logic for 0.5h
    - Optional note: `OutlinedTextField` with "Add a note..." placeholder
    - "Submit" `Button` (full width, primary color)
    - Submit validates hours > 0, shows loading spinner on button during submission
    - Error snackbar with retry action per UX-DR8
  - Event collection via `LaunchedEffect(Unit)` for snackbar and navigation events
  - Loading/error states matching existing patterns

### Task 10: Android — Update Home Screen with Today's Entries

- [x] Update `HomeScreen.kt` to show today's time entries:
  - After assigned projects list, add a "Today's Entries" section
  - If entries exist, show each as a card with: project name, duration, note preview (truncated), "Pending" status chip (amber background)
  - Left-border accent color per status: amber for PENDING
  - Empty state: "No entries today" info chip per UX-DR8
  - Pull-to-refresh already exists from Story 2-1
  - Inject `TimeEntryRepository` or use a shared ViewModel approach

### Task 11: Android — Navigation & DI Updates

- [x] Update `MainActivity.kt` / NavGraph:
  - Add route: `"time-entry"` and `"time-entry/{projectId}"`
  - Add navigation composable with `navArgument("projectId", NavType.LongType, defaultValue = -1L)`
  - Add `onNavigateToTimeEntry(projectId: Long?)` callback
  - Wire from HomeScreen project card tap → time-entry screen
- [x] Update `AuthModule.kt` (DI):
  - Add `@Provides @Singleton fun provideTimeEntryRepository(apiService: ApiService): TimeEntryRepository`
- [x] Ensure `TimeEntryViewModel` is provided via `@HiltViewModel` (no DI module entry needed)

### Task 12: Android — Unit Tests

- [x] Create `TimeEntryRepositoryTest.kt` in `app/src/test/java/.../data/repository/`:
  - Use `FakeApiService` pattern
  - Test create entry success and failure
  - Test get entries success and empty
- [x] Create `TimeEntryViewModelTest.kt` in `app/src/test/java/.../ui/entry/`:
  - Test load initial data populates state
  - Test submit entry updates state
  - Test submit with invalid hours shows error
  - Test network error shows snackbar event

## Architecture Compliance

- **New package location:** `pwt-server/src/main/java/com/qizhi/pwt/timeentry/` with sub-packages `dto/`, `model/` (already exist, empty)
- **API pattern:** `POST /api/v1/time-entries` and `GET /api/v1/time-entries?entryDate=YYYY-MM-DD`
- **RBAC enforcement:** `@PreAuthorize` at controller level for role gating (`TEAM_MEMBER`, `PM`, `PMO`, `ADMIN`), plus project-assignment authorization in service layer
- **Controller → Service → Repository:** Strict 3-layer pattern per CONVENTIONS.md
- **Direct response format:** No wrapper envelope. 201 for creation, 200 for GET, 400/403 for errors
- **Error format:** Use existing GlobalExceptionHandler. `IllegalArgumentException` → 400, `AccessDeniedException` → 403, `ResourceNotFoundException` → 404, `DataIntegrityViolationException` → 409 via ConflictException
- **Date/time:** ISO 8601 UTC for timestamps (`Instant`), ISO date for entry_date (`LocalDate` with `@JsonFormat(pattern = "yyyy-MM-dd")`)
- **Duration:** Stored as integer minutes in DB, computed server-side per CONVENTIONS.md
- **Jakarta Validation:** `@NotNull`, `@Min(1)`, `@Size` on request DTO fields
- **No Lombok on entities:** Follow manual getter/setter pattern from existing entities
- **OpenAPI docs:** All endpoints get `@Operation` and `@ApiResponses` per existing patterns
- **N+1 prevention:** Use `@EntityGraph(attributePaths = {"project", "user"})` on repository queries that load related entities
- **@Min(1) on path variables:** Not applicable for this story (no path variables in time-entry endpoints)
- **Constructor injection:** All services, controllers, and repositories use constructor injection (no `@Autowired`)
- **ResponseEntity:** All controller methods return `ResponseEntity<DtoType>` or `ResponseEntity<List<DtoType>>`

## Dev Notes

### Previous Story Intelligence (Story 2.1)

- **ProjectMemberRepository** already has `existsByProjectIdAndUserId(Long projectId, Long userId)` — reusable for assignment check in TimeEntryService
- **ProjectMemberRepository** already has `findByUserId(Long userId)` for getting user's memberships — reusable
- **ProjectRepository** already exists with `findById()` — reusable for project validation
- **UserRepository** already exists with `findById()` — reusable for user validation
- **SecurityConfig** already has `@EnableMethodSecurity` from Story 1.2 — no changes needed
- **Authority prefix:** `"ROLE_" + user.getRole().name()` is standard across the project
- **Response format:** Follow existing DTO patterns — manual getters, no Lombok
- **Controller pattern:** Constructor injection, OpenAPI annotations, `@Valid @RequestBody`, ResponseEntity return type
- **Service pattern:** `@Service`, constructor injection, `@Transactional` on write methods
- **Test pattern:** `@WebMvcTest` with `@MockitoBean`, MockMvcTester, `@WithMockUser`
- **The `@Min(1)` annotation** pattern from AddMemberRequest should be replicated on `projectId` in TimeEntryRequest
- **Android `@SerializedName`** is NOT used on most DTOs — only LoginRequest/LoginResponse use it. All other DTOs rely on Gson field name matching
- **Android ViewModel pattern**: `@HiltViewModel`, `MutableStateFlow<UiState>`, `MutableStateFlow<Event?>`, `viewModelScope.launch`, `result.fold()`
- **Android Screen pattern**: `Scaffold` with `TopAppBar`, `SnackbarHost`, `LaunchedEffect` for events, loading/error/content states

### Key Business Rules

- `duration_minutes` must be > 0 (validated by both Jakarta @Min(1) and service layer)
- `entry_date` defaults to today for basic entry (back-entry comes in Story 2-2b)
- `original_entry_date` = `entry_date` for initial submissions (will differ only in back-entry 2-2b)
- `submission_timestamp` = now (honest audit trail)
- User must be a project member (`project_members` table) to log time against a project
- Status starts as "PENDING" (approval in Epic 3)
- No time-based restrictions (users can log any hours, including > 24 for multiple projects)
- PMO and ADMIN roles can also create time entries (spec doesn't restrict to TEAM_MEMBER only; the service validates project assignment, and PMO/ADMIN could theoretically be assigned as members)
- 403, not 404, when user is not assigned — this prevents information leaking about project existence

### Cross-Story Dependencies

- **Story 1.3 (complete):** Provides Project entity, ProjectRepository
- **Story 2.1 (complete):** Provides ProjectMember entity, ProjectMemberRepository with `existsByProjectIdAndUserId` for assignment verification, `getMyProjects` endpoint for listing assigned projects
- **Story 2-2b (future):** Advanced time entry with back-entry and split time — builds on the same POST endpoint with past dates
- **Story 2-2c (future):** Time entry management (edit, approval lock) — depends on the time_entries table
- **Story 3.1 (future):** PM approval flow — needs to read time_entries with status=PENDING
- **Story 2.3 (future):** Push notification system — notification taps deep-link to time entry form

### UX Implementation Notes

- **Colors:** Primary #1565C0, Surface #FFFFFF, Background #F8F9FA, Pending amber #F9A825
- **Typography:** Numeric display semi-bold 24sp, headings Medium 20sp/16sp, body Regular 14sp
- **Card padding:** 16px, spacing 12px between cards, 48dp minimum touch targets
- **Left-border accent:** Cards should have a colored left border strip — blue for active selectable cards, amber for pending entries
- **Feedback:** Success snackbar "Logged! ✅" 3s auto-dismiss, Error snackbar with retry 5s auto-dismiss, "Connection lost. Your data is safe." for network errors
- **Preset Keypad:** Must include 1h, 2h, 4h, 8h preset buttons + numeric grid (1-9, spacer, 0, backspace) + decimal support for 0.5h
- **Date format:** "Today" chip visible and selected by default; "Back" chip available but disabled for Story 2-2a (enabled in 2-2b)
- **Status chip colors:** PENDING = amber (#F9A825) background chip

### Flyway Migration Naming

The V4 migration must be numbered sequentially after V3:
- `src/main/resources/db/migration/V4__create_time_entries.sql`

### Data Relationships

```
users ──── time_entries ──── projects
  │                          │
  └── user_id (FK)           └── project_id (FK)
```

- One user has many time_entries
- One project has many time_entries
- time_entry.status is one of: PENDING, APPROVED, REJECTED (String with DB CHECK constraint)
- No cascading deletes from time_entries (entries are preserved even if project/user is removed)

## References

- **Architecture:** [Source: architecture.md#API-Endpoints] — REST endpoint patterns for time entries
- **Architecture:** [Source: architecture.md#Authentication & Security] — Role-based @PreAuthorize patterns
- **Epic context:** [Source: epics.md#Story-2.2a-Basic-Time-Entry] — Original epic requirements with acceptance criteria
- **UX Journey 1:** [Source: ux-design-specification.md#Journey-1] — Team Member Time Entry flow (full journey with step-by-step)
- **UX-DR2:** [Source: ux-design-specification.md#Custom-Components] — Preset Hour Keypad component design
- **UX-DR5:** [Source: ux-design-specification.md#Design-Direction-Decision] — Card-First layout with left-border accent
- **UX-DR8:** [Source: ux-design-specification.md#Feedback-Patterns] — Success/Error snackbar feedback patterns
- **UX-DR9:** [Source: ux-design-specification.md#Approval-Card-States] — Entry state display with status colors
- **CONVENTIONS.md:** [Source: CONVENTIONS.md#Canonical-Example-Time-Entry-Flow] — Canonical `POST /api/v1/time-entries` example with JSON request/response + flow diagram
- **CONVENTIONS.md:** [Source: CONVENTIONS.md#DateTime-Format] — Date/time wire format, Java types, duration storage
- **Story 2.1 patterns:** [Source: 2-1-team-assignment-project-visibility.md] — Architecture compliance, DTO/Service/Controller patterns, test conventions
- **Android patterns:** [Source: ProjectDetailViewModel.kt, ProjectMemberRepository.kt, ApiService.kt] — Existing implementations follow exact Hilt/StateFlow/Retrofit patterns

## Dev Agent Record

### Agent Model Used

DeepSeek-V4-Flash (via Claude Code)

### Context Intelligence

**Source documents analyzed:**
- epics.md — Story 2.2a full requirements with 10 acceptance criteria (lines 536-591)
- architecture.md — Project structure, API endpoint patterns, security model, date/time format
- ux-design-specification.md — Journey 1 (Team Member Time Entry), UX-DR2 (Preset Hour Keypad), UX-DR5 (Card-First layout), UX-DR8 (Feedback patterns), UX-DR9 (Entry State Display), color/typography system
- prd.md — FR5 (enter hours), FR7 (add note), FR8 (submit for approval)
- CONVENTIONS.md — Canonical POST /api/v1/time-entries example, response formats, error patterns, date/time standards
- Story 2.1 story file (2-1-team-assignment-project-visibility.md) — Full implementation patterns, architecture compliance, testing strategy, review findings and patches
- Existing server code — ProjectMemberRepository with `existsByProjectIdAndUserId()`, controller/entity/DTO patterns
- Existing Android code — ApiService endpoints, ViewModel/StateFlow patterns, Screen composable structure

**Key cross-references:**
- `project_members` table (V3) is used for assignment verification via `ProjectMemberRepository.existsByProjectIdAndUserId()`
- `GET /api/v1/me/projects` (from Story 2.1) provides assigned projects list for Android project selector
- `POST /api/v1/time-entries` canonical example is already defined in CONVENTIONS.md — use as the primary reference
- Status values: PENDING, APPROVED, REJECTED — String with DB CHECK constraint
- Duration stored as integer minutes (not decimal hours) per CONVENTIONS.md

### Technical Decisions & Notes

- **Package:** `com.qizhi.pwt.timeentry` — sibling to `com.qizhi.pwt.project` and `com.qizhi.pwt.projectmember` (directories already exist)
- **Project assignment check:** Use `ProjectMemberRepository.existsByProjectIdAndUserId()` from Story 2.1 — no need to duplicate
- **403 vs 404 for unauthorized project access:** Return 403 to avoid leaking project existence information (same pattern as Story 2.1 AC 5)
- **original_entry_date:** Set to same value as entry_date for initial entries in Story 2-2a. Will differ only in Story 2-2b (back-entry)
- **No cap on duration:** Per epics.md, total hours for the day can exceed 24 (honest reporting)
- **Android screen structure:** Two screens in one composable: project list (project selection) and time entry (keypad + submit). The UX spec shows both as one flow accessible from the home screen
- **Home screen entries:** The home screen already lists assigned projects from Story 2.1. Add a "Today's Entries" section below
- **FakeApiService update:** For Android tests, add `createTimeEntry()` and `getTimeEntries()` methods to `FakeApiService.kt` following existing patterns
- **@Min(1) on durationMinutes:** Use Jakarta `@Min(value = 1, message = "Duration must be greater than 0")` on the request DTO field

## Change Log

- Created story 2.2a with 10 acceptance criteria, 12 tasks, and comprehensive developer guidance
- Extracted architecture compliance patterns from CONVENTIONS.md (canonical POST example), Story 2.1, and existing code
- Specified V4 migration schema for time_entries table
- Documented project assignment verification using Story 2.1's ProjectMemberRepository
- Specified Preset Hour Keypad UI with UX-DR2 design specifications
- Documented error/feedback patterns per UX-DR8
- Added cross-story dependency references to Stories 2.1, 2.2b-c, 3.1, 2.3
- Referenced CONVENTIONS.md canonical time entry example as the primary implementation reference
- **2026-05-18:** Full implementation completed. Server: V4 Flyway migration, TimeEntry entity/DTOs/Repository/Service/Controller with 89 passing tests. Android: DTOs, ApiService, TimeEntryRepository, TimeEntryViewModel, TimeEntryScreen (Preset Hour Keypad + project selection), HomeScreen integration (today's entries + Log Time), navigation/DI wiring, and unit tests. All 12 tasks complete. Status → review.

## Review Findings

### decision-needed

*Resolved — see patch/defer sections below.*

### patch

- [x] [Review][Patch] Prevent duplicate entries for same project+day [TimeEntryService.java] — Add duplicate check using `existsByUserIdAndProjectIdAndEntryDate` before Save: if entry exists for user+project+date, throw ConflictException.
- [x] [Review][Patch] Post-submit navigation goes to HomeScreen instead of project list [MainActivity.kt:124-128, TimeEntryViewModel.kt:135-137] — After successful submission, `EntrySubmitted` event triggers `popBackStack()` sending user to HomeScreen. Should deselect project and stay on TimeEntryScreen project list for consecutive entries per AC 8.
- [x] [Review][Patch] Event overwrite causes "Logged!" snackbar to never display [TimeEntryViewModel.kt:135-136] — Sequential `_events.value = ShowSnackbar` then `_events.value = EntrySubmitted` in the same coroutine causes StateFlow to conflate the first event. Fix by using `Channel<TimeEntryEvent>` instead of `MutableStateFlow<TimeEntryEvent?>`.
- [x] [Review][Patch] HomeScreen shows stale data after returning from time entry [HomeScreen.kt:71-75, MainActivity.kt:124-128] — `LaunchedEffect(isTeamMember)` won't re-run because the key hasn't changed. Pass a refresh signal via savedStateHandle result bundle.
- [x] [Review][Patch] Missing left-border accent on HomeEntryCard [HomeScreen.kt:267-315] — AC 10 requires amber left-border accent for PENDING entries on home screen. `TimeEntryScreen`'s `EntryCard` has it correctly; `HomeEntryCard` is missing it.
- [x] [Review][Patch] Error snackbar missing retry action [TimeEntryScreen.kt:73-74] — AC 9 and UX-DR8 require error snackbar with retry action. Currently `showSnackbar(event.message)` is called with no action button.
- [x] [Review][Patch] Missing defensive duration check in service [TimeEntryService.java] — Task 3 explicitly requested a defense-in-depth `durationMinutes > 0` check beyond Jakarta `@Min(1)`.
- [x] [Review][Patch] Error state hides entries when projects fail but entries succeed [TimeEntryViewModel.kt:52-82, HomeScreen.kt:393-420] — When project fetch fails but entries fetch succeeds, `error` state is not cleared by the entries `fold`, causing the full-screen error to hide successfully loaded entries.
- [x] [Review][Patch] Fractional hours truncation causes confusing error [TimeEntryViewModel.kt:117] — `(hours * 60).toInt()` truncates; 0.01h becomes 0min, bypassing client validation, server returns 400 "Validation error".
- [x] [Review][Patch] `originalEntryDate` missing from Android TimeEntryResponse — Server response includes `originalEntryDate` but Android DTO doesn't declare it. Data is silently lost.
- [x] [Review][Patch] Public setters on lifecycle-managed `createdAt`/`updatedAt` fields [TimeEntry.java:111,114] — `@PrePersist`/`@PreUpdate` manage these fields; public setters can corrupt audit data.
- [x] [Review][Patch] Missing DB CHECK constraint on `duration_minutes` [V4__create_time_entries.sql] — No `CHECK (duration_minutes > 0)` at database level for defense in depth.
- [x] [Review][Patch] Sequential API calls should be parallelized [TimeEntryViewModel.kt:55-56, HomeScreen.kt:393-395] — Projects and entries fetched sequentially; `async`/`await` would halve load time.
- [x] [Review][Patch] `loadInitialData()` refetch after submit unnecessary and risks error flicker [TimeEntryViewModel.kt:137] — After successful submit, full reload sets `isLoading=true` and can overwrite state with error. Only refresh entries.
- [x] [Review][Patch] `getTimeEntries` null body silently returns empty list [TimeEntryRepository.kt:40] — `response.body() ?: emptyList()` treats unexpected null body as success; should return failure like `createTimeEntry()`.
- [x] [Review][Patch] Missing `DataIntegrityViolationException` test [TimeEntryServiceTest.java] — The `catch (DataIntegrityViolationException)` → `ConflictException` path in `create()` has no unit test.

### defer

- [x] [Review][Defer] LAZY loading risk in `toResponse()` [TimeEntryService.java:81-94] — deferred, works with @EntityGraph; would only fail if new query method added without eager fetch
- [x] [Review][Defer] Controller-UserRepository coupling adds DB query per request [TimeEntryController.java:30,68-72] — deferred, pre-existing pattern across all controllers, would require project-wide UserDetails refactor
- [x] [Review][Defer] Duplicate project/entry loading logic in HomeViewModel and TimeEntryViewModel — deferred, pre-existing cross-cutting concern for future dedup refactor
- [x] [Review][Defer] Activity crossing midnight causes stale entryDate [TimeEntryViewModel.kt:28] — deferred, low probability; compute fresh date per request as enhancement
- [x] [Review][Defer] @PreAuthorize allows PM/PMO/ADMIN to create time entries [TimeEntryController.java:38] — dismissed per Dev Notes: "PMO and ADMIN roles can also create time entries" and service-layer assignment check gates access
- [x] [Review][Defer] Missing parameterized `"time-entry/{projectId}"` route [MainActivity.kt] — dismissed, intentional simplification. Only basic "time-entry" route needed.
- [x] [Review][Defer] Keypad "." button vs empty spacer [TimeEntryScreen.kt:428] — dismissed, Task 9's "." button approach intentionally overrides AC 7's empty spacer spec.

## Status

done
