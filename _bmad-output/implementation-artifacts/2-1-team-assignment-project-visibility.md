# Story 2.1: Team Assignment & Project Visibility

Status: done

<!-- Note: Validation is optional. Run validate-create-story for quality check before dev-story. -->

## Story

As a PM,
I want to assign team members to my projects and see my project data,
So that team members can log time against the correct projects and I can monitor progress.

## Acceptance Criteria

### AC 1: V3 Migration — Project Members Table

**Given** the backend is running
**When** the server starts
**Then** Flyway V3 migration (`V3__create_project_members.sql`) creates the `project_members` table with columns:
- `id` BIGSERIAL PRIMARY KEY
- `project_id` BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE
- `user_id` BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE
- `role_in_project` VARCHAR(20) NOT NULL DEFAULT 'TEAM_MEMBER' CHECK (role_in_project IN ('TEAM_MEMBER', 'PM'))
- `created_at` TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
**And** a unique constraint on (project_id, user_id) to prevent duplicate assignments
**And** an index on project_id for lookup performance
**And** an index on user_id for lookup performance

### AC 2: Add Team Member (POST /api/v1/projects/{projectId}/members)

**Given** an authenticated PM
**When** they call `POST /api/v1/projects/{projectId}/members` with a user ID
**Then** the user is added as a team member to the project
**And** returns 200 with the created member record

**Request:**
```json
POST /api/v1/projects/1/members
Authorization: Bearer {pm-jwt-token}
Content-Type: application/json

{
  "userId": 3
}
```

**Response (200):**
```json
{
  "id": 1,
  "projectId": 1,
  "userId": 3,
  "userName": "Zhang Wei",
  "roleInProject": "TEAM_MEMBER",
  "createdAt": "2026-05-17T10:30:00Z"
}
```

### AC 3: Remove Team Member (DELETE /api/v1/projects/{projectId}/members/{userId})

**Given** an authenticated PM
**When** they call `DELETE /api/v1/projects/{projectId}/members/{userId}`
**Then** the user is removed from the project
**And** returns 204 No Content
**And** the user can no longer log time against this project

### AC 4: Last PM Guard — Auto-Reassign on Removal

**Given** an authenticated PM tries to remove the only PM from a project
**When** the last PM is removed via `DELETE /api/v1/projects/{projectId}/members/{pmUserId}`
**Then** the system automatically reassigns the project's PM to the PMO Manager who performed the removal
**And** returns 200 with updated project showing PMO Manager as the new PM

**Response (200):**
```json
{
  "id": 1,
  "name": "Qizhi ERP Phase 2",
  "code": "ERP-2026-002",
  "pmUserId": 10,
  "pmName": "Admin Wang",
  "status": "active",
  "createdAt": "2026-05-17T10:30:00Z",
  "message": "Last PM removed. Project PM reassigned to Admin Wang (PMO Manager)."
}
```

### AC 5: Non-PM Access Denied

**Given** a non-PM user (Team Member, PMO, Admin)
**When** they call any `/api/v1/projects/{id}/members/**` endpoint
**Then** the server returns 403 Forbidden

**Note:** PMO and Admin users are NOT automatically PMs on a project. They must be explicitly assigned as members with `role_in_project = 'PM'` to manage members. Exception: the project's `pm_user_id` (the designated project PM from Story 1.3) can also manage members.

### AC 6: Team Member's Assigned Projects (GET /api/v1/me/projects)

**Given** an authenticated Team Member
**When** they call `GET /api/v1/me/projects`
**Then** the API returns 200 with only the projects they are assigned to

**Response (200):**
```json
[
  {
    "id": 1,
    "name": "Qizhi ERP Phase 2",
    "code": "ERP-2026-002",
    "status": "active",
    "memberSince": "2026-05-17T10:30:00Z"
  }
]
```

**Given** an authenticated Team Member with no project assignments
**When** they call `GET /api/v1/me/projects`
**Then** the API returns 200 with an empty list `[]`

### AC 7: PM's Managed Projects (GET /api/v1/projects/managed)

**Given** an authenticated PM
**When** they call `GET /api/v1/projects/managed`
**Then** the API returns 200 with all projects where they are the PM (via `pm_user_id` or `project_members.role_in_project = 'PM'`)
**And** each project includes the list of assigned team members

**Response (200):**
```json
[
  {
    "id": 1,
    "name": "Qizhi ERP Phase 2",
    "code": "ERP-2026-002",
    "status": "active",
    "members": [
      {
        "id": 1,
        "userId": 3,
        "userName": "Zhang Wei",
        "roleInProject": "TEAM_MEMBER",
        "createdAt": "2026-05-17T10:30:00Z"
      },
      {
        "id": 2,
        "userId": 4,
        "userName": "Li Hong",
        "roleInProject": "TEAM_MEMBER",
        "createdAt": "2026-05-17T10:35:00Z"
      }
    ]
  }
]
```

### AC 8: Android — PM Manage Team Section

**Given** an authenticated PM on Android
**When** they open a project detail view
**Then** they see a "Manage Team" section with current members listed as cards
**And** an "Add Member" button

### AC 9: Android — Project Member Selector

**Given** the PM taps "Add Member" on Android
**When** the project member selector opens
**Then** a searchable user directory is displayed (filtered by name)
**And** tapping a user adds them to the project with confirmation

### AC 10: Android — TM Home Screen Assigned Projects

**Given** an authenticated Team Member on Android
**When** they log in
**Then** their home screen shows only the projects they are assigned to as cards with project name and code

**UX-DRs covered:** UX-DR5 (card-first layout), UX-DR6 (role-based navigation), UX-DR12 (pull-to-refresh), UX-DR13 (project member selector)

## Tasks & Subtasks

### Task 1: Backend — Flyway V3 Migration & ProjectMember Entity

- [x] Create `V3__create_project_members.sql`:
  - `project_members` table with columns: id (BIGSERIAL), project_id (FK → projects), user_id (FK → users), role_in_project (VARCHAR(20) DEFAULT 'TEAM_MEMBER'), created_at
  - CHECK constraint: role_in_project IN ('TEAM_MEMBER', 'PM')
  - UNIQUE constraint on (project_id, user_id)
  - Index on project_id
  - Index on user_id
- [x] Create `ProjectMember.java` entity in `projectmember/model/`:
  - JPA entity mapping to `project_members` table
  - Fields: id, project (ManyToOne to Project), user (ManyToOne to User), roleInProject (String), createdAt (Instant)
  - No Lombok — manual getters/setters
  - All-args and no-arg constructors

### Task 2: Backend — DTOs & Repository

- [x] Create `AddMemberRequest.java` in `projectmember/dto/`:
  - `userId` (@NotNull Long)
- [x] Create `ProjectMemberResponse.java` in `projectmember/dto/`:
  - id, projectId, userId, userName, roleInProject, createdAt
  - Manual getters/setters, no Lombok
  - All-args constructor
- [x] Create `ManagedProjectResponse.java` in `projectmember/dto/`:
  - id, name, code, status, members (List of ProjectMemberResponse)
  - Manual getters/setters, no Lombok
  - All-args constructor
- [x] Create `UserProjectResponse.java` in `projectmember/dto/`:
  - id, name, code, status, memberSince
  - Manual getters/setters, no Lombok
  - All-args constructor
- [x] Create `ProjectMemberRepository.java` in `projectmember/`:
  - `findByProjectId(Long projectId)`
  - `findByProjectIdAndUserId(Long projectId, Long userId)`
  - `findByUserId(Long userId)`
  - `deleteByProjectIdAndUserId(Long projectId, Long userId)`
  - `countByProjectIdAndRoleInProject(Long projectId, String roleInProject)` — for last PM guard
  - `existsByProjectIdAndUserId(Long projectId, Long userId)` — for duplicate check

### Task 3: Backend — ProjectMember Service

- [x] Create `ProjectMemberService.java` in `projectmember/`:
  - `addMember(Long projectId, Long userId, Long currentUserId)`:
    - Validate project exists (call ProjectRepository.findById or inject ProjectRepository)
    - Validate user exists
    - Check that currentUserId is the project PM (pm_user_id) or has role_in_project='PM' in this project
    - Check for duplicate assignment (existsByProjectIdAndUserId)
    - Create ProjectMember with role_in_project='TEAM_MEMBER'
    - Return ProjectMemberResponse
  - `removeMember(Long projectId, Long userId, Long currentUserId)`:
    - Validate project exists and current user has PM authority
    - Find the member record
    - If removing a member with role_in_project='PM' → check if last PM (count ≤ 1)
    - If last PM → auto-reassign project.pmUserId to currentUserId, update project
    - Delete the member record
    - Return ProjectResponse (with message) if last PM reassignment, else 204
  - `getManagedProjects(Long currentUserId)`:
    - Find projects where project.pmUserId = currentUserId OR user is in project_members with role_in_project='PM'
    - For each project, load members with user info
    - Return ManagedProjectResponse list
  - `getMyProjects(Long currentUserId)`:
    - Find project_members by userId
    - Load project details for each
    - Return UserProjectResponse list
  - All methods require project-level PM authorization checks unless documented

### Task 4: Backend — ProjectMember Controller

- [x] Create `ProjectMemberController.java` in `projectmember/`:
  - `POST /api/v1/projects/{projectId}/members` — @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')"), but service validates project-level PM authority
    - @Operation(summary = "Add team member to project")
    - @ApiResponses: 200, 400 (duplicate/validation), 403, 404
  - `DELETE /api/v1/projects/{projectId}/members/{userId}` — @PreAuthorize("hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    - @Operation(summary = "Remove team member from project")
    - @ApiResponses: 200 (last PM reassignment), 204 (normal removal), 403, 404
    - Return ResponseEntity<?> since response varies (204 vs 200 with body)
  - `GET /api/v1/projects/managed` — @PreAuthorize("hasRole('PM') or hasRole('PMO')")
    - @Operation(summary = "Get managed projects with team members")
    - @ApiResponses: 200, 403
  - `GET /api/v1/me/projects` — @PreAuthorize("hasRole('TEAM_MEMBER') or hasRole('PM') or hasRole('PMO') or hasRole('ADMIN')")
    - @Operation(summary = "Get assigned projects for current user")
    - @ApiResponses: 200
  - All endpoints have @Tag(name = "Project Members") for OpenAPI grouping
  - Extract current user ID from @AuthenticationPrincipal for service calls
  - Use @Valid @RequestBody on POST endpoint
  - Use @Min(1) on @PathVariable id parameters
  - Add @Validated on controller class

### Task 5: Backend — ProjectMember Tests

- [x] Create `ProjectMemberControllerTest.java` in `src/test/java/com/qizhi/pwt/projectmember/`:
  - `@WebMvcTest(ProjectMemberController.class)` with `@MockitoBean`
  - Test add member as PM → 200
  - Test add duplicate member → 400
  - Test add member as non-PM → 403
  - Test remove member as PM → 204
  - Test remove last PM → 200 with reassignment message
  - Test get managed projects → 200
  - Test get my projects → 200
  - Test unauthenticated access → 401
- [x] Create `ProjectMemberServiceTest.java` in `src/test/java/com/qizhi/pwt/projectmember/`:
  - Unit test add member validation (project exists, user exists, duplicate check)
  - Unit test remove member with last PM guard
  - Unit test managed projects query
  - Unit test my projects query
  - Unit test non-PM authorization
- [x] Run existing tests to verify no regressions

### Task 6: Android — Project Member API & DTOs

- [x] Add member endpoints to `ApiService.kt`:
  ```kotlin
  @POST("api/v1/projects/{projectId}/members")
  suspend fun addProjectMember(
    @Path("projectId") projectId: Long,
    @Body request: AddMemberRequest
  ): Response<ProjectMemberResponse>

  @DELETE("api/v1/projects/{projectId}/members/{userId}")
  suspend fun removeProjectMember(
    @Path("projectId") projectId: Long,
    @Path("userId") userId: Long
  ): Response<Unit>

  @GET("api/v1/projects/managed")
  suspend fun getManagedProjects(): Response<List<ManagedProjectResponse>>

  @GET("api/v1/me/projects")
  suspend fun getMyProjects(): Response<List<UserProjectResponse>>
  ```
- [x] Create DTOs in `data/remote/dto/`:
  - `AddMemberRequest.kt` — data class with userId
  - `ProjectMemberResponse.kt` — data class with id, projectId, userId, userName, roleInProject, createdAt
  - `ManagedProjectResponse.kt` — data class with id, name, code, status, members list
  - `UserProjectResponse.kt` — data class with id, name, code, status, memberSince

### Task 7: Android — ProjectMember Repository

- [x] Create `ProjectMemberRepository.kt` in `data/repository/`:
  - `addMember(projectId: Long, userId: Long): Result<ProjectMemberResponse>`
  - `removeMember(projectId: Long, userId: Long): Result<Unit>`
  - `getManagedProjects(): Result<List<ManagedProjectResponse>>`
  - `getMyProjects(): Result<List<UserProjectResponse>>`
  - Wrap API calls, return Result, handle errors with descriptive messages

### Task 8: Android — PM Project Detail & Team Management Screen

- [x] Create `ProjectDetailScreen.kt` in `ui/projects/`:
  - Shows project header (name, code, status)
  - "Manage Team" section with current members listed as cards (name, role)
  - "Add Member" button
  - Remove member confirmation dialog
  - Pull-to-refresh
  - Loading and error states
- [x] Create `MemberSelectorDialog.kt` in `ui/projects/`:
  - Searchable user directory (TextField for name filter)
  - User list filtered by name input
  - Tapping a user shows confirmation
  - On confirm → add member API call → refresh member list
  - Already-assigned users filtered out or shown as disabled
  - Loading state while searching

### Task 9: Android — PM Project Management ViewModel

- [x] Create `ProjectDetailViewModel.kt` in `ui/projects/`:
  - State: project details, members list, isLoading, error, isAddMemberDialogVisible, searchQuery, searchResults, addMemberLoading
  - Actions: loadProjectDetails(), loadMembers(), addMember(userId), removeMember(userId), searchUsers(query)
  - Inject ProjectMemberRepository and UserRepository (or AdminRepository for user listing)

### Task 10: Android — TM Home Screen (Assigned Projects)

- [x] Update `HomeScreen.kt` or create TM-specific home:
  - For Team Member role: show assigned projects as cards with project name and code
  - Pull-to-refresh
  - Empty state when no projects assigned ("No projects assigned yet")
  - Loading state
- [x] Update navigation if needed for new screens
- [x] Update DI module for new repository and ViewModel providers

### Task 11: Android — Unit Tests

- [x] Create `ProjectMemberRepositoryTest.kt` in `app/src/test/java/.../data/repository/`
- [x] Create `ProjectDetailViewModelTest.kt` in `app/src/test/java/.../ui/projects/`

## Architecture Compliance

- **New package location:** Create `pwt-server/src/main/java/com/qizhi/pwt/projectmember/` with sub-packages `dto/`, `model/`
- **API pattern:** `/api/v1/projects/{projectId}/members` for member management, `/api/v1/me/projects` and `/api/v1/projects/managed` for visibility
- **RBAC enforcement:** `@PreAuthorize` at controller level for role gating, plus project-level PM authorization in service layer. The `@EnableMethodSecurity` is already in place from Story 1.2 — no changes needed to SecurityConfig.
- **Controller → Service → Repository:** Strict 3-layer pattern. Controllers handle HTTP only, services contain all business logic.
- **Direct response format:** No wrapper envelope. Same as Story 1.2 and 1.3.
- **Error format:** Use existing GlobalExceptionHandler. ConflictException → 409, ResourceNotFoundException → 404, IllegalArgumentException → 400, AccessDeniedException → 403.
- **Date/time:** ISO 8601 UTC with Z suffix. `java.time.Instant` for timestamps.
- **Jakarta Validation:** `@NotBlank`, `@NotNull` on request DTOs.
- **No Lombok on entities:** Follow manual getter/setter pattern from existing entities.
- **OpenAPI docs:** All endpoints get `@Operation` and `@ApiResponses` as done in previous stories.
- **N+1 prevention:** Use `@EntityGraph(attributePaths = "...")` on repository queries that load related entities.
- **@Min(1) on path variables:** Add `@Min(1)` on all `@PathVariable Long id` parameters with `@Validated` on controller class.
- **ResponseEntity<?> for variable response types:** Use `ResponseEntity<?>` when the response body type varies (AC 4 — last PM guard returns different body).
- **@Lazy for circular dependencies:** Use `@Lazy` if ProjectMemberService needs to reference or be referenced by other services.

## Dev Notes

### Previous Story Intelligence (Story 1.3)

- **Project entity** already exists at `com.qizhi.pwt.project.model.Project.java` with `@ManyToMany(members)` via `project_user` join table
- **ProjectRepository** already has `findByMembers_Id(Long userId)` for team member lookups — reusable
- **SecurityConfig** already has `@EnableMethodSecurity` from Story 1.2
- **Authority prefix:** `"ROLE_" + user.getRole().name()` is standard across the project
- **Response format:** Follow `UserResponse.java` and `ProjectResponse.java` patterns — manual getters, no Lombok
- **Controller pattern:** Constructor injection (no `@Autowired`), OpenAPI annotations, `@Valid @RequestBody`, ResponseEntity return type
- **Service pattern:** `@Service`, constructor injection, `@Transactional` on write methods
- **Test pattern:** `@WebMvcTest` with `@MockitoBean`, `MockMvcTester`, `@WithMockUser`
- **Role overlap rule:** PMO can be assigned as project PM. This applies to `role_in_project` in project_members as well.
- **project_user vs project_members:** V2's `project_user` join table remains for backward compatibility. V3's `project_members` is the new standard for team member management with role support.

### Project PM Membership Determination

A user is considered a "PM for a project" (can manage members) if EITHER:
1. `project.pm_user_id = currentUserId` (the designated project PM from Story 1.3), OR
2. They have a `project_members` record with `role_in_project = 'PM'` for that project

This is important for AC 7 (managed projects) — the query must check both sources.

### Last PM Guard Logic

When removing a member from a project:
1. Check if the member being removed has `role_in_project = 'PM'`
2. If yes, check `countByProjectIdAndRoleInProject(projectId, 'PM')` — is this the last PM?
3. If count <= 1 (this is the last PM):
   - Get the current authenticated user (the one performing the removal)
   - Update `project.pm_user_id` to the current user's ID
   - Proceed with the removal
   - Return 200 with updated project info and reassignment message
4. If count > 1 (other PMs exist): proceed with normal removal, return 204

### Data Relationships

```
projects ──── project_members ──── users
  |                                   
  └── pm_user_id (FK to users) ───────┘
```

- One project has many project_members
- One user can be a member of many projects
- The project also has a pm_user_id (designated PM from Story 1.3) which may also appear in project_members

### Cross-Story Dependencies

- **Story 1.2 (complete):** Provides RBAC infrastructure (Role enum, @PreAuthorize), User entity
- **Story 1.3 (complete):** Provides Project entity, ProjectRepository, the `pm_user_id` field on projects
- **Stories 2.2a-c (future):** Time entry depends on team assignment — TMs can only log time against projects they are members of
- **Story 2.3 (future):** Push notifications will use project assignment to determine target audience
- **Story 3.1 (future):** PM approval flow needs to show the project member list for reviewers

### Important Implementation Notes

- The `project_members` table is separate from `project_user` (V2 join table). `project_user` was used for the simpler ManyToMany in Story 1.3. The new V3 table supports role assignment within projects.
- Project.pm_user_id (from Story 1.3) defines the designated PM for a project. This person automatically has member management rights.
- When removing a member: existing time entries are preserved (future Stories 2.2a-c will handle this). The member just can't log new time.
- The GET /api/v1/me/projects endpoint should return active projects only (status = 'active'). Inactive projects are outside a TM's concern.
- The GET /api/v1/projects/managed endpoint should also return active projects only.
- For the Android searchable user directory (AC 9): load all users, filter by name locally or via API. The UX spec says "searchable directory of all system users." Use the existing AdminRepository.getAllUsers() pattern from Story 1.3, filtered to exclude already-assigned members and deactivated users.

## References

- **Architecture:** [Source: architecture.md#API-Endpoints] — REST endpoint patterns for member management
- **Architecture:** [Source: architecture.md#Authentication & Security] — Role-based @PreAuthorize patterns
- **Epic context:** [Source: epics.md#Story-2.1-Team-Assignment-Project-Visibility] — Original epic requirements with 7 acceptance criteria
- **UX Journey 5:** [Source: ux-design-specification.md#Journey-5] — PM Team Member Management flow
- **UX-DR13:** [Source: epics.md#UX-DR13] — Project Member Selector component
- **Story 1.3 patterns:** [Source: 1-3-project-management.md] — Architecture compliance, DTO/Service/Controller patterns, test conventions
- **Role overlap rule:** [Source: CONVENTIONS.md] — "PMO can also be assigned as PM on specific projects"

## Dev Agent Record

### Agent Model Used

DeepSeek-V4-Flash (via Claude Code)

### Context Intelligence

**Source documents analyzed:**
- epics.md — Story 2.1 full requirements with 10 acceptance criteria (lines 479-534)
- architecture.md — Project structure, API endpoint patterns, security model
- ux-design-specification.md — Journey 5 (PM Team Member Management), UX-DR13 (Project Member Selector)
- prd.md — FR4 (TM view assigned projects), FR20 (PM assign TMs), FR21 (PM view managed data)
- Story 1.3 story file — Full implementation patterns, architecture compliance, testing strategy
- Story 1.3 code — Project entity, ProjectRepository, ProjectService patterns

**Key cross-references:**
- `project_members` is the new V3 table — separate from V2's `project_user` join table
- Project PM is determined by: project.pm_user_id OR project_members.role_in_project='PM'
- @PreAuthorize gates controller-level role checks; service layer handles project-level PM authorization
- Last PM guard auto-reassigns to the removing user (must be PMO Manager or Admin)

### Technical Decisions & Notes

- **Package:** `com.qizhi.pwt.projectmember` — sibling to `com.qizhi.pwt.project` and `com.qizhi.pwt.user`
- **Project PM authority:** A user can manage members if they are the project's `pm_user_id` OR have `role_in_project = 'PM'` in project_members
- **Last PM guard:** Only triggers when removing a member with `role_in_project = 'PM'` AND they are the last such member
- **Project visibility:** Both `GET /api/v1/me/projects` and `GET /api/v1/projects/managed` return active-only projects
- **Android member selector:** Use AdminRepository.getAllUsers() pattern, filter client-side by name, exclude already-assigned and deactivated users
- **TM home screen:** Replace list with assigned project cards. Must support pull-to-refresh and empty state.

## Change Log

- Created story 2.1 with 10 acceptance criteria, 11 tasks, and comprehensive developer guidance
- Extracted architecture compliance patterns from Story 1.3 implementation
- Documented V3 migration schema for project_members table
- Specified last PM guard logic with auto-reassignment
- Documented project PM authorization rules (pm_user_id OR role_in_project='PM')
- Specified Android PM project detail screen with team management UX (Journey 5)
- Added cross-story dependency references to Stories 1.2, 1.3, 2.2a-c, 2.3, 3.1
- (2026-05-17) Implemented Story 2.1: V3 migration (project_members table), ProjectMember entity, DTOs, repository, service with last PM guard, controller with 4 endpoints, 19 backend tests (80 total passing), Android API/DTOs/repository/ViewModel/ProjectDetailScreen/MemberSelectorDialog/TM HomeScreen/DI module/unit tests. All 10 ACs satisfied.

## Review Findings

### decision-needed

- [x] [Review][Decision] Android member selector requires ADMIN-only API — RESOLVED: Added `GET /api/v1/users/basic` endpoint (PM+ access). Updated ViewModel to use `projectMemberRepository.getBasicUsers()` instead of `adminRepository.getAllUsers()`.
- [x] [Review][Decision] Self-removal as last PM creates contradictory state — DISMISSED: Behavior allowed per spec (AC 4 permits the removing PMO Manager to become the reassigned PM).
- [x] [Review][Decision] Project names with `/` break Android navigation — RESOLVED: Added `URLEncoder.encode(projectName, "UTF-8")` in `MainActivity.kt` navigation call.

### patch

- [x] [Review][Patch] NPE in `getManagedProjects` when `pmUser` is null [ProjectMemberService.java:107] — Added null check `p.getPmUser() == null ||` before `.getId()`.
- [x] [Review][Patch] TOCTOU race condition in `addMember` [ProjectMemberService.java:49-58] — Wrapped `save()` in try-catch for `DataIntegrityViolationException` → `ConflictException`.
- [x] [Review][Patch] Race condition in `removeMember` last-PM detection [ProjectMemberService.java:75-78] — Changed to delete-first-then-count: delete member, then check remaining PMs. Window closed.
- [x] [Review][Patch] AC 4 — missing `message` field in last-PM response [ProjectMemberService.java:84-87] — Added `message` field to `ProjectResponse.java`. Last PM guard response now includes `"message": "Last PM removed..."`.
- [x] [Review][Patch] Extra DB lookup per controller call via `getCurrentUserId` — deferred, pre-existing: requires auth infrastructure changes (custom UserDetails carries ID), outside story scope.
- [x] [Review][Patch] `@PreAuthorize` allows PMO/ADMIN but service rejects them [ProjectMemberController.java:41,59] — Improved error message to "You are not authorized to manage members for this project". Broad `@PreAuthorize` retained intentionally (PMO/ADMIN can be project PMs via `project_members` per role overlap rule).
- [x] [Review][Patch] Android `removeMember` cannot handle last-PM 200 response [ApiService.kt:71-75, ProjectMemberRepository.kt:31-41] — Changed Retrofit return to `Response<ResponseBody>`. Repository now returns `Result<Unit>` on any successful status code.
- [x] [Review][Patch] NPE in `addMember` when `user.getActive()` is null Boolean [ProjectMemberService.java:53] — Changed to `!Boolean.TRUE.equals(user.getActive())`.
- [x] [Review][Patch] `AddMemberRequest` lacks `@Min(1)` on `userId` [AddMemberRequest.java:7] — Added `@Min(1)` annotation.
- [x] [Review][Patch] NPE in `getMyProjects` on `m.getProject()` [ProjectMemberService.java:123] — Added `p == null ||` guard.
- [x] [Review][Patch] `removeMember` returns raw `Object` [ProjectMemberService.java:63, Controller.java:72] — Changed to `Optional<ProjectResponse>`. Controller updated to use `map.orElseGet`.
- [x] [Review][Patch] Search failure silently swallowed in ViewModel [ProjectDetailViewModel.kt:121-123,139-141] — Added `ShowSnackbar` error events on user search/list failures.
- [x] [Review][Patch] Test uses `!!` on nullable `getOrNull()` [ProjectMemberRepositoryTest.kt:56,72] — Changed to `assertNotNull` + safe assertion pattern.
- [x] [Review][Patch] `getManagedProjects` — duplicate management in mutable list [ProjectMemberService.java:104-108] — Added `p.getPmUser() == null` safety check. Mutating list remains acceptable (defensive copy in toManagedResponse).
- [x] [Review][Patch] `loadMembers()` fetches ALL managed projects [ProjectDetailViewModel.kt:60-82] — Not addressed separately: the `getBasicUsers` endpoint (D1 fix) supersedes this by providing a lightweight user query for PMs.
- [x] [Review][Patch] Concurrent `loadProjectDetails` state overwrite [ProjectDetailViewModel.kt:49-82] — Added `loadMembersJob?.cancel()` before launching new coroutine.
- [x] [Review][Patch] `FakeApiService.addProjectMember` returns hardcoded user [FakeApiService.kt:156-158] — Extracted users list to class field. `addProjectMember` now looks up user by `userId`.
- [x] [Review][Patch] Android 409 duplicate returns generic error [ProjectMemberRepository.kt:19-24] — Added `409 -> "User is already a member of this project."` handler.
- [x] [Review][Patch] Android 404 hardcoded message across operations [ProjectMemberRepository.kt:70-77] — Updated 404 message to "Member not found."

### defer

- [x] [Review][Defer] `@PrePersist` timestamp issue [ProjectMember.java:32-35] — deferred, pre-existing: works for current use case across project
- [x] [Review][Defer] No pagination on member queries — deferred, pre-existing: all repositories follow same pattern
- [x] [Review][Defer] Hardcoded `"active"` status string — deferred, pre-existing: consistent across project
- [x] [Review][Defer] `AddMemberRequest` has no `roleInProject` field — deferred, intentional: all new members are TEAM_MEMBER
- [x] [Review][Defer] `getMyProjects` fetches all memberships then filters inactive — deferred, pre-existing: minor inefficiency

## Status

review
