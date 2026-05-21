---
stepsCompleted:
  - step-01-extract-requirements
  - step-02-design-epics
  - step-03-create-stories
inputDocuments:
  - prd.md
  - architecture.md
  - ux-design-specification.md
workflowType: 'epics-and-stories'
status: 'stories-created'
completedAt: '2026-05-17'
project_name: 'bmad01'
---

# bmad01 - Epic Breakdown

## Overview

This document provides the complete epic and story breakdown for bmad01, decomposing the requirements from the PRD, UX Design, and Architecture requirements into implementable stories.

## Requirements Inventory

### Functional Requirements

FR1: All users can log in with their credentials
FR2: The system enforces role-based access (Team Member, PM, PMO Manager, System Administrator)
FR3: The System Administrator can create, update, and deactivate user accounts
FR4: Team Members can view their assigned projects
FR5: Team Members can enter working hours against a project for a specific date
FR6: Team Members can split time across multiple projects on the same day
FR7: Team Members can add a note to each time entry
FR8: Team Members can submit time entries for approval
FR9: Team Members can edit unapproved entries
FR10: Team Members can enter time for past dates (back-entry); the system records the actual submission timestamp
FR11: Once an entry is approved, the Team Member cannot modify it
FR12: PMs can view pending time entries grouped by team member
FR13: PMs can approve time entries
FR14: PMs can reject time entries with a comment
FR15: PMs can view summary rollups and individual entries across projects
FR16: Team Members can view rejection comments, edit, and resubmit
FR17: PMO Managers can override and correct approved entries
FR18: PMO Managers can create projects with codes
FR19: PMO Managers can assign PMs to specific projects
FR20: PMs can assign team members to the projects they manage
FR21: PMs can view data for the projects they manage
FR22: PMO Managers can view all projects across the organization
FR23: The system sends daily push reminders to Team Members on weekdays
FR24: Reminders skip weekends and company holidays
FR25: Tapping the notification opens the time entry form
FR26: PMO Managers can export time data filtered by project, person, day, and month
FR27: PMs can export time data for the projects they manage
FR28: System Administrators can manage the holiday calendar (add/edit/remove dates)
FR29: System Administrators have unrestricted access to all system data

### NonFunctional Requirements

NFR1: App loads and displays login within 3 seconds on a standard network connection
NFR2: Time entry submission completes within 2 seconds
NFR3: PM dashboard loads with summary data within 3 seconds
NFR4: Data export generates within 5 seconds for a month of data
NFR5: All data transmitted between app and server is encrypted in transit (HTTPS/TLS)
NFR6: Passwords are stored using industry-standard hashing
NFR7: Role-based access control is enforced server-side, not only in the UI
NFR8: Session tokens expire after a defined period of inactivity

### Additional Requirements (Architecture)

- AR1: Backend must use Java 21+ with Spring Boot 4.0.x framework
- AR2: Database must be PostgreSQL 18.4 (production) with H2 in-memory (development)
- AR3: Database migrations managed via Flyway (versioned SQL files)
- AR4: Authentication via JWT (single bearer token, 24h expiry, no refresh token)
- AR5: Android client must use Kotlin with Jetpack Compose (BOM 2026.04.01, Material3 1.4.0)
- AR6: Android DI via Hilt, HTTP via Retrofit + OkHttp with JWT interceptor
- AR7: Android navigation via Compose Navigation with role-based nav graphs
- AR8: RESTful API documented via Springdoc OpenAPI 3.0.3
- AR9: Push notifications via Firebase Cloud Messaging (FCM)
- AR10: Real-time updates via client polling (15-30s interval) — no WebSocket
- AR11: Infrastructure on Alibaba Cloud (single ECS instance + RDS PostgreSQL)
- AR12: Deployment via CI-built Spring Boot JAR + signed APK distribution
- AR13: Server-side RBAC enforcement via Spring Security @PreAuthorize annotations
- AR14: API versioned via URL path prefix (/api/v1/)
- AR15: JWT token stored in Android EncryptedSharedPreferences
- AR16: Jakarta Bean Validation on all request DTOs
- AR17: Single @ControllerAdvice for all exception handling with standard JSON error format
- AR18: ISO 8601 UTC date/time format across all layers

### UX Design Requirements

- UX-DR1: Implement custom Approval Card component with left-border color status bar, inline approve/reject actions, and three states (pending/approved/rejected)
- UX-DR2: Implement custom Preset Hour Keypad component with 1h/2h/4h/8h presets, numeric keypad, and decimal support (0.5h)
- UX-DR3: Implement Material 3 color system with primary #1565C0, status colors (green/amber/red), and dark mode support
- UX-DR4: Implement Noto Sans SC typography scale with Material 3 type scale for Chinese + Latin text support
- UX-DR5: Implement Material 3 Card-First layout with 8px grid, 16px card padding, and left-border accent colors for status
- UX-DR6: Implement role-based navigation (stack for Team Member, bottom nav + stack for PM/PMO/Admin)
- UX-DR7: Implement notification-to-entry deep link flow (tap notification → opens time entry form with today's date pre-selected)
- UX-DR8: Implement status feedback patterns (success snackbar, error snackbar, confirmation dialog, inline validation)
- UX-DR9: Implement empty states for "no entries", "no pending approvals", "no projects assigned"
- UX-DR10: Implement WCAG 2.1 AA accessibility (4.5:1 contrast, 48dp touch targets, TalkBack support, content descriptions)
- UX-DR11: Implement dark mode via Material 3 dynamic dark color scheme
- UX-DR12: Implement pull-to-refresh on all list/dashboard screens
- UX-DR13: Implement Project Member Selector component with searchable user directory (Phase 2)
- UX-DR14: Implement Status Timeline Chip component for entry audit trail (Phase 2)
- UX-DR15: Implement Admin User Management screen with CRUD and deactivation flow
- UX-DR16: Implement Admin Holiday Calendar screen with date picker, holiday types, and calendar grid
- UX-DR17: Implement PMO dashboard with budget vs actual visual indicators
- UX-DR18: Implement export format selection bottom sheet (CSV/Excel) with date range filter
- UX-DR19: Support system font scaling up to 200% and respect Android "Remove animations" setting

### FR Coverage Map

FR1: Epic 1 - User login
FR2: Epic 1 - Role-based access enforcement
FR3: Epic 1 - Admin creates, updates, deactivates user accounts
FR4: Epic 2 - Team Members view assigned projects
FR5: Epic 2 - Enter working hours against a project
FR6: Epic 2 - Split time across multiple projects
FR7: Epic 2 - Add notes to time entries
FR8: Epic 2 - Submit time entries for approval
FR9: Epic 2 - Edit unapproved entries
FR10: Epic 2 - Back-entry with submission timestamp
FR11: Epic 2 - Lock approved entries from modification
FR12: Epic 3 - View pending entries grouped by team member
FR13: Epic 3 - Approve time entries
FR14: Epic 3 - Reject time entries with comment
FR15: Epic 3 - View summary rollups across projects
FR16: Epic 3 - View rejection comments, edit, resubmit
FR17: Epic 3 - PMO override approved entries
FR18: Epic 1 - Create projects with codes
FR19: Epic 1 - Assign PMs to projects
FR20: Epic 2 - PM assigns team members to projects
FR21: Epic 2 - PM views managed project data
FR22: Epic 1 - PMO views all projects
FR23: Epic 2 - Daily push reminders on weekdays
FR24: Epic 2 - Skip weekends and company holidays
FR25: Epic 2 - Notification opens time entry form
FR26: Epic 3 - PMO exports filtered time data
FR27: Epic 3 - PM exports managed project data
FR28: Epic 4 - Admin manages holiday calendar
FR29: Epic 4 - Admin unrestricted system access

## Epic List

### Epic 1: Core Foundation
Users can log in with credentials and the system enforces role-based access. System Administrators can create, update, and deactivate user accounts. PMO Managers can create projects with unique codes, assign PMs, and view all projects across the organization.

**Implementation notes:** User CRUD (FR3) included here to eliminate dependency on Epic 4 — system is usable from day 1 without Phase 2. Project ID must support real-time uniqueness validation. Admin self-deactivation guard applies (at least one System Admin must always exist). **ⓘ Roles are not mutually exclusive — PMO Manager can also be a PM on specific projects. Permission checks evaluate both the user's role and project-level assignments.** User-facing value is invisible but foundational.
**FRs covered:** FR1, FR2, FR3, FR18, FR19, FR22

#### Story 0.0: Design System Foundation

As a developer,
I want to establish a reusable Material 3 design system with brand colors, typography, components, and accessibility baseline,
So that all screens share consistent styling, interaction patterns, and accessibility support without duplicated effort.

**Acceptance Criteria:**

**Given** the Android project is scaffolded
**When** the Material 3 theme is configured
**Then** the color scheme uses primary #1565C0 with derived palette (on-primary #FFFFFF, primary-container #D1E4FF, surface #FFFFFF, background #F8F9FA)
**And** status colors are defined: Approved #2E7D32 (green), Pending #F9A825 (amber), Rejected #D32F2F (red)
**And** dark mode colors are defined: background #1A1C1E, surface #2D3033, primary #9ECAFF
**And** the system supports automatic dark mode switching via Material 3 dynamic color scheme

**Given** the typography system is configured
**When** the app loads
**Then** Noto Sans SC is set as the default typeface
**And** Material 3 type scale is applied: headings Medium 20sp, body Regular 14sp, label Medium 14sp, caption Regular 12sp, numeric entry SemiBold 24sp

**Given** the component library is initialized
**When** the app theme is active
**Then** Card component defaults are set: 12px elevation, 12dp corner radius, 16px content padding
**And** Card left-border accent pattern is defined (4dp left border, color varies by status)
**And** all touch targets meet 48dp minimum size
**And** focus indicators are visible for TalkBack and keyboard navigation

**Given** the feedback pattern catalog is defined
**When** any screen shows user feedback
**Then** success actions use Snackbar with ✅ icon (3s auto-dismiss)
**And** errors use Snackbar with ❌ icon and retry button (5s auto-dismiss)
**And** destructive actions (deactivate, delete) use AlertDialog confirmation
**And** inline validation errors appear below the relevant field
**And** info states use Snackbar or Chip (3s auto-dismiss)

**Given** the empty state component is defined
**When** a list screen has no items
**Then** a centered message with illustration and optional CTA is displayed
**And** three variants exist: "No entries yet", "No pending approvals", "No projects assigned"

**Given** the Status Timeline Chip component is defined
**When** displayed
**Then** it shows a horizontal stepper with icon + timestamp per status change
**And** states are: Submitted (clock icon, gray), Pending (hourglass, amber), Approved (checkmark, green), Rejected (X, red with comment preview)

**Given** accessibility defaults are configured
**When** the app renders any interactive element
**Then** all Icon and Image composables include contentDescription
**And** all interactive elements are at least 48dp touch target
**And** text/background pairs meet WCAG 2.1 AA contrast (≥4.5:1 body, ≥3:1 large text)
**And** the app respects system "Remove animations" setting for reduced motion
**And** layouts are tested at 200% system font size without truncation

**UX-DRs covered:** UX-DR3 (color system), UX-DR4 (typography), UX-DR5 (card-first layout), UX-DR8 (feedback patterns), UX-DR9 (empty states), UX-DR10 (accessibility), UX-DR11 (dark mode), UX-DR14 (status timeline chip), UX-DR19 (font scaling)

#### Story 0.1: Project Conventions & Repository Setup

As a developer,
I want a shared conventions document and API specification framework established before coding begins,
So that all team members write consistent code, follow the same patterns, and have a single source of truth for API contracts.

**Acceptance Criteria:**

**Given** the repository is initialized
**When** the project root is viewed
**Then** a `CONVENTIONS.md` file exists documenting: naming conventions (DB snake_case, API kebab-case, Java camelCase), API response format (direct response, no wrapper), error format (JSON with status/error/message/timestamp), date/time format (ISO 8601 UTC with Z suffix), service layer pattern (Controller → Service → Repository), and role enum (TEAM_MEMBER / PM / PMO / ADMIN)

**Given** CONVENTIONS.md is created
**When** a developer reads it
**Then** the time entry flow (`POST /api/v1/time-entries`) is documented as the canonical pattern example
**And** the role overlap rule is documented: "PMO can also be assigned as PM on specific projects — permission checks evaluate both the user's role and project-level assignments"

**Given** the backend project is scaffolded
**When** the project compiles
**Then** Springdoc OpenAPI 3.0.3 is configured via `springdoc-openapi-starter-webmvc-ui` dependency
**And** the API docs are accessible at `/swagger-ui.html` in dev mode
**And** an initial OpenAPI specification is generated from the first controller

**Given** the Android project is scaffolded
**When** the project compiles
**Then** a `docs/` directory exists at project root with subdirectories: `api/`, `guides/`, `references/`, `runbooks/`

**Given** the OpenAPI spec is the source of truth
**When** any backend story adds or modifies API endpoints
**Then** the acceptance criteria for that story must include "OpenAPI spec updated for new/modified endpoints"

---

### Story 1.1: Login & Authentication

As a user,
I want to log in with my credentials and receive a JWT token,
So that I can access the PWT system securely and the server knows my identity and role.

**Acceptance Criteria:**

**Given** a fresh backend deployment
**When** the server starts for the first time
**Then** Flyway V1 migration creates the `users` table
**And** a seed admin user is available for login

**Given** valid credentials
**When** a user calls `POST /api/v1/auth/login`
**Then** the API returns 200 with a JWT bearer token and user info (id, name, role)

**Given** invalid credentials
**When** a user calls `POST /api/v1/auth/login`
**Then** the API returns 401 Unauthorized with a standard error response

**Given** a valid JWT token
**When** the Android app makes an authenticated request
**Then** the OkHttp interceptor attaches the Bearer token to the `Authorization` header

**Given** no token or an expired token
**When** a request reaches a protected endpoint
**Then** the server returns 401 Unauthorized
**And** the Android app redirects to the login screen

**Given** the Android app is freshly installed
**When** the user opens the app
**Then** the login screen is displayed with username/password fields and a Login button (Material 3 themed, primary color #1565C0)

**Given** valid credentials entered on the login screen
**When** the user taps "Login"
**Then** the app calls the login API
**And** on success, stores the JWT token in EncryptedSharedPreferences
**And** navigates to the role-based home screen

**Given** a network error during login
**When** the API call fails
**Then** the app displays an error snackbar with retry option

**FRs covered:** FR1
**NFRs covered:** NFR1 (login ≤3s), NFR5 (HTTPS/TLS), NFR6 (BCrypt password hashing), NFR8 (token expiry)

**UX-DRs covered:** UX-DR6 (role-based navigation — login redirects to role-appropriate home)

#### Story 1.2: Role-Based Access Control & Admin User Management

As a System Administrator,
I want to create, update, and deactivate user accounts with role assignments,
So that only authorized personnel can access the system with appropriate permissions.

**Acceptance Criteria:**

**Given** the users table exists from Story 1.1
**When** the server starts
**Then** no additional migration is required (reuses existing users table)

**Given** an authenticated admin user
**When** they call `POST /api/v1/users`
**Then** the API creates a new user with name, email, role (TEAM_MEMBER / PM / PMO / ADMIN), and department
**And** returns 201 with the created user details
**And** a temporary password is BCrypt-hashed before storage

**Given** an authenticated admin user
**When** they call `GET /api/v1/users`
**Then** the API returns 200 with a list of all users with their status (active/inactive)

**Given** an authenticated admin user
**When** they call `PUT /api/v1/users/{id}`
**Then** the API updates the user's name, email, role, or department
**And** returns 200 with the updated user

**Given** an authenticated admin user
**When** they call `DELETE /api/v1/users/{id}` (soft-deactivate)
**Then** the user is marked as inactive (returns 204)
**And** the deactivated user cannot log in

**Given** an admin tries to deactivate the last active System Admin account
**When** the deactivation request is submitted
**Then** the server returns 409 Conflict with message "Cannot deactivate the last System Administrator"

**Given** an admin tries to deactivate a PM or PMO assigned to active projects
**When** the deactivation request is submitted
**Then** the system automatically reassigns all active projects to the PMO Manager performing the deactivation (or falls back to another PMO if self-deactivation)
**And** proceeds with deactivation

**Given** a non-admin user (Team Member, PM, PMO)
**When** they call any `/api/v1/users/**` endpoint
**Then** the server returns 403 Forbidden

**Given** the Android admin user management screen
**When** the admin views the user list
**Then** users are displayed as cards with name, role chip, and status indicator (Active/Inactive)
**And** an "Add User" button is available

**Given** the admin taps "Deactivate" on an active user
**When** the confirmation dialog is accepted
**Then** the user status changes to Inactive with success feedback

**Given** an admin creates a new user via `POST /api/v1/users`
**When** the user record is created
**Then** the system generates a random temporary password (BCrypt-hashed for storage)
**And** the response includes the temporary password (plaintext) for the admin to share with the user

**Given** any authenticated user
**When** they call `PUT /api/v1/users/me/password` with their current password and a new password
**Then** the server validates the current password
**And** if valid, updates to the new password (BCrypt-hashed)
**And** returns 200 with success message

**Given** an authenticated user provides an incorrect current password
**When** they call `PUT /api/v1/users/me/password`
**Then** the server returns 400 with message "Current password is incorrect"

**Given** a user logs in with the temporary password for the first time
**When** authentication succeeds
**Then** the Android app should prompt the user to set a new password (optional — can be shown as a banner or skipped)

**FRs covered:** FR2, FR3
**NFRs covered:** NFR7 (server-side RBAC enforcement)

#### Story 1.3: Project Management

As a PMO Manager,
I want to create projects with unique codes and assign PMs to them,
So that the organization's project portfolio is structured and accountable PMs can be designated.

**Acceptance Criteria:**

**Given** the backend is running
**When** the server starts
**Then** Flyway V2 migration creates the `projects` table with columns: id, name, code (unique), description, pm_user_id (FK to users), status (active/inactive), created_at, updated_at

**Given** an authenticated PMO Manager
**When** they call `POST /api/v1/projects` with name, code, and optional description
**Then** the API creates the project and returns 201 with project details

**Given** a PMO Manager submits a project with a duplicate code
**When** the `POST /api/v1/projects` request is processed
**Then** the server returns 409 Conflict with message "Project code already exists"

**Given** an authenticated PMO Manager
**When** they call `PUT /api/v1/projects/{id}/assign-pm` with a valid PM user ID
**Then** the project's pm_user_id is updated
**And** the API returns 200 with the updated project

**Given** an authenticated PMO Manager
**When** they call `GET /api/v1/projects`
**Then** the API returns 200 with all projects, each showing name, code, assigned PM name, and status

**Given** a non-PMO user (Team Member, PM, Admin)
**When** they call `POST /api/v1/projects` or `PUT /api/v1/projects/{id}/assign-pm`
**Then** the server returns 403 Forbidden

**Given** the Android PMO project management screen
**When** the PMO opens the "Manage Projects" section
**Then** all projects are displayed as cards with name, code, assigned PM, and status chip
**And** a "Create Project" button is visible

**Given** the PMO taps "Create Project"
**When** they enter project name, code, and optional description
**Then** the code field validates uniqueness in real-time (async check on input)
**And** invalid/duplicate code shows inline error before submission

**Given** a project is successfully created on Android
**When** the API returns success
**Then** the app shows a success snackbar
**And** redirects to the option "Assign PM now?" with a PM selector

**Given** the PMO taps "Assign PM" on a project
**When** they select a PM from the user list (filtered to users with PM role OR PMO role — PMO can be a project PM)
**Then** the assignment is saved
**And** the project card updates to show the new PM name

**FRs covered:** FR18, FR19, FR22

#### Story 1.4: Infrastructure & Deployment Setup

As a developer,
I want cloud infrastructure provisioned and deployment pipelines configured,
So that the application can be deployed, accessed securely, and delivered to users.

**Acceptance Criteria:**

**Given** the Alibaba Cloud account is available
**When** infrastructure provisioning completes
**Then** a single ECS instance (Ubuntu 22.04 LTS, minimum 2GB RAM) is created for the Spring Boot backend
**And** Alibaba Cloud RDS for PostgreSQL 18.4 instance is provisioned
**And** security group rules allow inbound HTTPS (443) and SSH (22, restricted to admin IPs)

**Given** the RDS instance is ready
**When** the database is configured
**Then** the application database `pwtdb` is created with UTF-8 encoding
**And** the database user `pwtapp` is created with minimal CRUD permissions
**And** SSL/TLS for database connections is enabled

**Given** the backend application is built
**When** the CI/CD pipeline runs
**Then** `./gradlew build` compiles, runs tests, and packages the Spring Boot JAR
**And** the JAR is deployed to the ECS instance via the pipeline
**And** the backend runs as a systemd service (`pwt-server`) with auto-restart on failure
**And** the `application-prod.yml` profile is active with RDS connection details (environment variables, not hardcoded)

**Given** the backend is deployed
**When** the service starts
**Then** HTTPS is configured via Let's Encrypt or Alibaba Cloud SSL certificate
**And** HTTP traffic redirects to HTTPS
**And** the API is accessible at an internal domain with TLS termination

**Given** the Android APK needs distribution
**When** the CI pipeline builds the release APK
**Then** the APK is signed with the release keystore
**And** the signed APK is uploaded to an internal download location
**And** a version manifest is updated with version code, version name, and download URL

**Given** Firebase Cloud Messaging is configured
**When** the FCM integration is set up
**Then** a Firebase project is created for PWT
**And** the Android app is registered in the Firebase project with package name `com.qizhi.pwt`
**And** the server key is stored as an environment variable on the ECS instance
**And** the `google-services.json` file is included in the Android project

**Given** the development environment is configured
**When** a developer clones the repository and runs `./gradlew bootRun`
**Then** the backend starts on `localhost:8080` with H2 in-memory database (dev profile)
**And** the Android emulator connects to `http://10.0.2.2:8080`

**ARs covered:** AR11 (Alibaba Cloud), AR12 (CI/CD)

---

### Epic 2: Time Entry & Team Management
Team Members can view assigned projects, log hours with notes, split time, submit entries, edit unapproved entries, and enter back-dated time with transparent timestamps. PMs can assign team members to projects and view managed project data. The system sends daily push reminders (holiday-aware, notification opens entry form).

**Implementation notes:** Entry screen must clearly indicate which project is currently selected to prevent wrong-project errors. Preset hour keypad (1h/2h/4h/8h) with decimal support (0.5h) is critical for sub-30s entry target. Push notification deep link must open directly to entry form with today pre-selected. **FCM integration must be Story 1 priority (not deferred)** — notifications are the primary habit driver. **However, FCM may be unreliable on Chinese Android devices (Huawei, Xiaomi, Oppo) — polling (60s interval) is the primary reliable path; FCM is the fast-path enhancement.** **Consider adaptive notification frequency: reduce push frequency for consistent submitters, increase for inconsistent ones, to prevent notification fatigue.** PM team assignment includes guard against removing last PM from a project. Holiday calendar is Phase 2 — seed hardcoded Chinese public holidays or skip holiday checking in Phase 1.
**FRs covered:** FR4, FR5, FR6, FR7, FR8, FR9, FR10, FR11, FR20, FR21, FR23, FR24, FR25

#### Story 2.1: Team Assignment & Project Visibility

As a PM,
I want to assign team members to my projects and see my project data,
So that team members can log time against the correct projects and I can monitor progress.

**Acceptance Criteria:**

**Given** the backend is running
**When** the server starts
**Then** Flyway V3 migration creates the `project_members` join table with columns: id, project_id (FK), user_id (FK), role_in_project, created_at

**Given** an authenticated PM
**When** they call `POST /api/v1/projects/{projectId}/members` with a user ID
**Then** the user is added as a team member to the project
**And** returns 200 with updated member list

**Given** an authenticated PM
**When** they call `DELETE /api/v1/projects/{projectId}/members/{userId}`
**Then** the user is removed from the project
**And** returns 204 No Content
**And** the user can no longer log time against this project

**Given** an authenticated PM tries to remove the only PM from a project
**When** the last PM is removed via `DELETE /api/v1/projects/{projectId}/members/{pmUserId}`
**Then** the system automatically reassigns the project's PM to the PMO Manager who performed the removal
**And** returns 200 with updated project showing PMO Manager as the new PM

**Given** a non-PM user (Team Member, PMO, Admin)
**When** they call any `/api/v1/projects/{id}/members/**` endpoint
**Then** the server returns 403 Forbidden

**Given** an authenticated Team Member
**When** they call `GET /api/v1/me/projects`
**Then** the API returns 200 with only the projects they are assigned to

**Given** an authenticated PM
**When** they call `GET /api/v1/projects/managed`
**Then** the API returns 200 with all projects where they are the PM
**And** each project includes the list of assigned team members

**Given** an authenticated PM on Android
**When** they open a project detail view
**Then** they see a "Manage Team" section with current members listed as cards
**And** an "Add Member" button

**Given** the PM taps "Add Member" on Android
**When** the project member selector opens
**Then** a searchable user directory is displayed (filtered by name)
**And** tapping a user adds them to the project with confirmation

**Given** an authenticated Team Member on Android
**When** they log in
**Then** their home screen shows only the projects they are assigned to as cards with project name and code

**UX-DRs covered:** UX-DR5 (card-first layout), UX-DR6 (role-based navigation), UX-DR12 (pull-to-refresh), UX-DR13 (project member selector)

#### Story 2.2a: Basic Time Entry

As a Team Member,
I want to log my working hours for today against an assigned project using the preset hour keypad,
So that I can complete a time entry in under 30 seconds.

**Acceptance Criteria:**

**Given** the backend is running
**When** the server starts
**Then** Flyway V4 migration creates the `time_entries` table with columns: id, user_id (FK), project_id (FK), entry_date, duration_minutes (int), note, status (PENDING / APPROVED / REJECTED), rejection_reason, submission_timestamp, original_entry_date, created_at, updated_at

**Given** an authenticated Team Member assigned to a project
**When** they call `POST /api/v1/time-entries` with project_id, entry_date=today, duration_minutes (>0), and optional note
**Then** the API creates the entry with status PENDING and submission_timestamp set to now
**And** returns 201 with the created entry

**Given** a Team Member submits a time entry with duration_minutes = 0 or negative
**When** the `POST /api/v1/time-entries` request is processed
**Then** the server returns 400 with validation error "Duration must be greater than 0"

**Given** a Team Member submits a time entry for a project they are not assigned to
**When** the `POST /api/v1/time-entries` request is processed
**Then** the server returns 403 Forbidden

**Given** the Android time entry screen opens
**When** the screen loads
**Then** today's date is pre-selected
**And** assigned projects are displayed as selectable cards with left-border accent

**Given** the Team Member taps a project card
**When** the Preset Hour Keypad appears
**Then** preset buttons show 1h, 2h, 4h, 8h
**And** a numeric keypad allows custom input including decimal (0.5h)
**And** tapping a preset fills the value and highlights the selected button
**And** each button is at least 48x48dp (accessibility minimum)

**Given** the Team Member has entered hours and optional note
**When** they tap "Submit"
**Then** the app validates (hours > 0)
**And** calls `POST /api/v1/time-entries`
**And** on success, shows "Logged! ✅" snackbar
**And** returns to the project list for additional entry if the user has more projects

**Given** a network error during submission
**When** the API call fails
**Then** the app shows an error snackbar with retry option
**And** the entered data is preserved (not lost)

**Given** a PENDING entry exists
**When** the Team Member views their entries for today on the home screen
**Then** each entry shows project name, hours, note preview, and "Pending" status chip

**FRs covered:** FR5, FR7, FR8
**NFRs covered:** NFR2 (submit ≤2s)
**UX-DRs covered:** UX-DR2 (preset hour keypad), UX-DR5 (card-first layout), UX-DR7 (notification deep link), UX-DR8 (feedback patterns), UX-DR9 (entry state display), UX-DR12 (pull-to-refresh)

#### Story 2.2b: Advanced Time Entry — Back-Entry & Split Time

As a Team Member,
I want to log time for past dates and split my hours across multiple projects on the same day,
So that my time tracking is accurate even when I forget to log on the day itself or work on multiple projects.

**Acceptance Criteria:**

**Given** a Team Member wants to log time for a past date
**When** they call `POST /api/v1/time-entries` with entry_date set to a past date
**Then** the entry is created with submission_timestamp = now (honest audit trail)
**And** original_entry_date is also stored for transparency
**And** returns 201 with the created entry

**Given** a Team Member is assigned to multiple projects
**When** they submit separate time entries for each project on the same date
**Then** each entry is created independently
**And** the total hours for the day can exceed 24 (honest reporting — no artificial cap)

**Given** the Android time entry screen
**When** the screen opens
**Then** the date field allows selecting any past date via DatePicker
**And** the selected date is clearly displayed

**Given** a Team Member has submitted one entry for today on Android
**When** the submission succeeds
**Then** the app returns to the project list with the remaining projects still available for selection
**And** a "Done" option exits the entry flow

**FRs covered:** FR6, FR10
**UX-DRs covered:** UX-DR5 (card-first layout), UX-DR8 (feedback patterns), UX-DR12 (pull-to-refresh)

#### Story 2.2c: Time Entry Management — Edit & Approval Lock

As a Team Member,
I want to edit my pending entries and know that approved entries cannot be changed,
So that I can correct mistakes before approval and trust the integrity of locked data.

**Acceptance Criteria:**

**Given** an authenticated Team Member
**When** they call `GET /api/v1/time-entries?date=YYYY-MM-DD&status=PENDING`
**Then** the API returns 200 with all pending entries for that date

**Given** a PENDING time entry owned by the Team Member
**When** they call `PUT /api/v1/time-entries/{id}` with updated duration_minutes or note
**Then** the entry is updated and returns 200
**And** the original submission_timestamp is preserved (only content is updated)

**Given** an APPROVED time entry
**When** the Team Member calls `PUT /api/v1/time-entries/{id}`
**Then** the server returns 409 Conflict with message "Cannot modify an approved entry"

**Given** a REJECTED time entry
**When** the Team Member calls `PUT /api/v1/time-entries/{id}` with corrections
**Then** the entry is updated and returns 200
**And** status remains REJECTED until explicitly resubmitted (resubmission handled in Epic 3)

**Given** an authenticated Team Member on Android
**When** they view pending entries
**Then** each pending entry shows an "Edit" button

**Given** the Team Member taps "Edit" on a pending entry
**When** the edit screen opens with pre-filled values
**Then** they can update hours or note and tap "Save"
**And** on success, the entry updates and shows a success snackbar

**Given** the Team Member views an APPROVED entry on Android
**When** the entry detail is displayed
**Then** all fields are read-only with a banner "Approved — cannot be modified"
**And** no Edit or Delete button is available

**FRs covered:** FR9, FR11
**UX-DRs covered:** UX-DR9 (entry state display), UX-DR14 (status timeline chip)

#### Story 2.3: Push Notification System

As a Team Member,
I want to receive daily push reminders on weekdays that open directly to the time entry form,
So that I never forget to log my hours and can complete the task in seconds.

**Acceptance Criteria:**

**Given** the backend scheduling is configured
**When** the server starts
**Then** `NotificationScheduler` is enabled with a daily cron trigger on weekdays (e.g., 6pm Monday–Friday)

**Given** the cron triggers on a weekend (Saturday or Sunday)
**When** the scheduler evaluates the current date
**Then** no notifications are sent

**Given** the cron triggers on a weekday
**When** the scheduler evaluates a Team Member's entries for today
**Then** if the user has no entries for today, a push notification is sent via FCM
**And** if the user already has entries, the notification is skipped for that user

**Given** a Team Member has registered their device
**When** they log in on Android
**Then** the app obtains an FCM token via `FirebaseMessagingService.onNewToken()`
**And** sends the token to `POST /api/v1/fcm-token`

**Given** a device FCM token is registered
**When** the server needs to send a push notification to that user
**Then** `FcmService` sends a Firebase Cloud Messaging request with title "Time to log your hours" and body "Log today's hours for {{project_count}} project(s)"
**And** the notification includes a deep link action to open the time entry form

**Given** the Android device receives the push notification
**When** the user taps the notification
**Then** the app opens to the time entry screen with today's date pre-selected
**And** the assigned projects list is loaded and ready

**Given** the Android app is in the background
**When** the push notification arrives
**Then** the notification appears in the system tray with the PWT icon and the reminder message

**Given** a Team Member has no entries for today and hasn't submitted
**When** they miss a day
**Then** they receive another reminder the next weekday (no back-to-back same-day spam)

**Given** the FCM delivery fails or the device lacks Google Play Services (common on Chinese Android devices)
**When** the notification is not delivered
**Then** the polling mechanism (every 60s) serves as the fallback notification path
**And** no user data is lost — all entry data is server-authoritative

**Implementation notes:** FCM may be unreliable on Chinese Android devices (Huawei, Xiaomi, Oppo). Polling is the primary reliable path; FCM is the fast-path enhancement. Holiday calendar is Phase 2 (Epic 4) — for Phase 1, seed a hardcoded list of Chinese public holidays or skip holiday checking and rely on weekday-only logic.

**FRs covered:** FR23, FR24, FR25
**UX-DRs covered:** UX-DR7 (notification deep link)

---

### Epic 3: Approval & Reporting
PMs can view pending entries grouped by team member, approve/reject with comments, and view rollups. Team Members can see rejection reasons, edit, and resubmit. PMO can override approved entries. PMO and PMs can export filtered time data by project, person, day, and month.

**Implementation notes:** Approval card with inline approve/reject actions is critical for single-session PM review. Touch targets must be ≥48dp for mobile usability. Export must differentiate PM-scoped vs PMO org-wide data access. **CSV column format must be validated with finance stakeholders — do not assume compatibility.** Budget vs actual visual indicators should be included in PMO dashboard.
**ⓘ Role design note: PMO Manager can also be assigned as PM to specific projects. For those projects, the PMO Manager sees PM-level views (approval queue, team management) alongside their org-wide PMO access. The system should not treat roles as mutually exclusive — permission checks check both the user's role and their project-level assignments.**
**FRs covered:** FR12, FR13, FR14, FR15, FR16, FR17, FR26, FR27

#### Story 3.1: PM Approval Flow

As a Project Manager,
I want to view pending time entries grouped by team member and approve or reject them with comments,
So that I can efficiently close the week with accurate, verified time data.

**Acceptance Criteria:**

**Given** an authenticated PM
**When** they call `GET /api/v1/projects/managed/entries/pending`
**Then** the API returns 200 with pending entries grouped by team member
**And** each entry shows: team member name, project name, date, duration_minutes, note, submission_timestamp

**Given** an authenticated PM reviews a pending entry
**When** they call `POST /api/v1/time-entries/{id}/approve`
**Then** the entry status changes to APPROVED
**And** returns 200 with the updated entry
**And** an approval audit record is created with PM id and timestamp

**Given** an authenticated PM reviews a pending entry
**When** they call `POST /api/v1/time-entries/{id}/reject` with a non-empty comment
**Then** the entry status changes to REJECTED
**And** returns 200 with the updated entry and the rejection comment
**And** a rejection audit record is created with PM id, comment, and timestamp

**Given** a PM tries to reject without a comment
**When** they call `POST /api/v1/time-entries/{id}/reject` with empty comment
**Then** the server returns 400 with validation error "Rejection comment is required"

**Given** a non-PM user (Team Member, PMO, Admin)
**When** they call approve/reject endpoints on entries outside their authority
**Then** the server returns 403 Forbidden

**Given** a PM tries to approve an already-approved entry
**When** they call `POST /api/v1/time-entries/{id}/approve`
**Then** the server returns 409 Conflict with message "Entry is already approved"

**Given** an authenticated PM opens the Android approval screen
**When** the screen loads
**Then** pending entries are displayed grouped by team member (section headers with member name)
**And** each entry is shown as an Approval Card with left-border status bar (amber for pending)

**Given** the PM views an Approval Card
**When** the card is expanded
**Then** it shows: member name, project name, hours, date, note, and two action buttons (Approve / Reject)

**Given** the PM taps "Approve" on an Approval Card
**When** the action is confirmed
**Then** the card status updates to "Approved" with green left-border
**And** a success snackbar appears
**And** the entry moves to the approved section or disappears from the pending list

**Given** the PM taps "Reject" on an Approval Card
**When** the rejection dialog opens
**Then** a text field for comment is displayed with a "Submit" button
**And** the "Submit" button is disabled until a non-empty comment is entered
**And** on submission, the card shows "Rejected" with red left-border

**Given** two PMs open the same pending entry simultaneously
**When** both attempt to approve via `POST /api/v1/time-entries/{id}/approve`
**Then** the first request succeeds (status → APPROVED)
**And** the second request returns 409 Conflict with message "Entry was already approved by another user"
**And** the Android client displays a snackbar: "This entry was already approved"

**Given** the Android approval list screen
**When** the screen loads or the user swipes down
**Then** pull-to-refresh is supported, re-fetching the pending entries list

**FRs covered:** FR12, FR13, FR14
**UX-DRs covered:** UX-DR1 (approval card), UX-DR8 (feedback patterns)

#### Story 3.2: PM Dashboard, Resubmission & PMO Override

As a Project Manager,
I want to see summary rollups across my projects and have team members resubmit rejected entries,
So that I can monitor project health at a glance and the team can correct errors efficiently.

**Acceptance Criteria:**

**Given** an authenticated PM
**When** they call `GET /api/v1/projects/managed/summary?period=daily`
**Then** the API returns 200 with total hours per project for today, per-team-member breakdown, and pending/approved/rejected counts

**Given** an authenticated PM
**When** they call `GET /api/v1/projects/managed/summary?period=weekly`
**Then** the API returns 200 with total hours per project for the current week, plus comparison to previous week

**Given** an authenticated PM opens the Android dashboard
**When** the screen loads
**Then** a summary view shows total hours per project as cards
**And** period toggle buttons (Daily / Weekly / Monthly) allow switching views
**And** each project card shows budget vs actual hours (if budget data is available) or raw totals

**Given** a Team Member whose entry was rejected with a comment
**When** they call `GET /api/v1/me/entries?status=REJECTED`
**Then** the API returns 200 with all rejected entries including rejection reason and rejecting PM name

**Given** a Team Member views a rejected entry on Android
**When** they open the entry detail
**Then** the rejection comment is displayed alongside the original entry data
**And** a "Edit & Resubmit" button is available

**Given** a Team Member taps "Edit & Resubmit" on a rejected entry
**When** they update the hours or note and tap "Submit"
**Then** the entry is re-created with status PENDING and a new submission_timestamp
**And** the original rejection history is preserved (audit trail)

**Given** an authenticated PMO Manager
**When** they call `POST /api/v1/time-entries/{id}/override` on an APPROVED entry with corrected values and an audit note
**Then** the entry values are updated
**And** an override audit record is created with PMO id, timestamp, and note
**And** returns 200 with the corrected entry

**Given** a non-PMO user tries to override an approved entry
**When** they call `POST /api/v1/time-entries/{id}/override`
**Then** the server returns 403 Forbidden

**Given** the Android PM dashboard screen
**When** the user swipes down on the summary view
**Then** pull-to-refresh re-fetches the summary data and pending counts

**FRs covered:** FR15, FR16, FR17
**UX-DRs covered:** UX-DR14 (status timeline chip), UX-DR17 (PMO dashboard budget indicators), UX-DR12 (pull-to-refresh)

#### Story 3.3: Reporting & Export

As a PMO Manager (or PM),
I want to export filtered time data in CSV or Excel format,
So that I can share accurate reports with stakeholders and finance.

**Acceptance Criteria:**

**Given** an authenticated PMO Manager
**When** they call `GET /api/v1/reports/export?format=csv&dateFrom=2026-01-01&dateTo=2026-01-31`
**Then** the server generates a CSV file with columns: date, user_name, project_name, project_code, duration_hours, note, status, submission_timestamp
**And** returns the file with Content-Type text/csv and Content-Disposition attachment

**Given** an authenticated PMO Manager
**When** they call `GET /api/v1/reports/export?format=xlsx&dateFrom=2026-01-01&dateTo=2026-01-31`
**Then** the server generates an Excel (.xlsx) file with the same columns

**Given** an authenticated PMO Manager
**When** they add optional query params `&projectId=X&userId=Y`
**Then** the export is filtered to only that project and/or user

**Given** an authenticated PM
**When** they call `GET /api/v1/reports/export?dateFrom=2026-01-01&dateTo=2026-01-31`
**Then** the export includes only entries from projects they manage
**And** does not include entries from projects outside their scope

**Given** a non-PMO, non-PM user (Team Member)
**When** they call the export endpoint
**Then** the server returns 403 Forbidden

**Given** the export request covers a large data range
**When** the server generates the file
**Then** it completes within 5 seconds (NFR4)

**Given** an authenticated PMO or PM opens the Android export screen
**When** the bottom sheet opens
**Then** it shows format selection (CSV / Excel)
**And** date range picker (from / to)
**And** optional project filter dropdown (PMO sees all projects; PM sees only managed projects)
**And** optional user filter (PMO only)

**Given** all filters are set
**When** the user taps "Export"
**Then** the app calls the export API
**And** on success, downloads the file and shows a share/download dialog

**Given** the export format is CSV
**When** the file is generated
**Then** the CSV includes UTF-8 BOM encoding for Chinese Windows Excel compatibility
**And** column headers are in English: date, user_name, project_name, project_code, duration_hours, note, status

**Given** the export format is XLSX
**When** the file is generated
**Then** the Excel columns auto-size to fit content

**FRs covered:** FR26, FR27
**NFRs covered:** NFR4 (export ≤5s)
**UX-DRs covered:** UX-DR18 (export bottom sheet)

---

### Epic 4: System Administration
System Administrators can manage the holiday calendar and have unrestricted access to all system data.

**Implementation notes:** Phase 2 epic (post-MVP). Holiday calendar supports single-date addition (MVP); bulk import deferred. Holiday conflicts show both entries. Notifications engine must respect holiday calendar entries to skip reminders.
**FRs covered:** FR28, FR29

#### Story 4.1: Holiday Calendar Management

As a System Administrator,
I want to manage the company holiday calendar,
So that the notification system skips holidays and team members are not disturbed on non-working days.

**Acceptance Criteria:**

**Given** the backend is running
**When** the server starts
**Then** Flyway V5 migration creates the `holidays` table with columns: id, date (DATE, unique), name, type (PUBLIC / COMPANY), created_at, updated_at

**Given** an authenticated System Administrator
**When** they call `POST /api/v1/holidays` with date, name, and type
**Then** the holiday is created and returns 201

**Given** an authenticated System Administrator submits a duplicate date
**When** they call `POST /api/v1/holidays` with an existing date
**Then** the server returns 409 Conflict with message "Holiday already exists for this date"

**Given** an authenticated System Administrator
**When** they call `GET /api/v1/holidays?year=2026`
**Then** the API returns 200 with all holidays for that year
**And** each entry shows date, name, and type (PUBLIC / COMPANY)

**Given** an authenticated System Administrator
**When** they call `DELETE /api/v1/holidays/{id}`
**Then** the holiday is removed and returns 204

**Given** a non-admin user
**When** they call any `/api/v1/holidays/**` endpoint
**Then** the server returns 403 Forbidden

**Given** the NotificationScheduler evaluates whether to send a reminder
**When** the current date matches a holiday in the database
**Then** the notification is skipped for all users

**Given** the Android admin holiday calendar screen
**When** the admin opens the Calendar tab
**Then** a month grid view is displayed with colored markers on holiday dates (blue=public, green=company)

**Given** the admin taps a date on the calendar
**When** no holiday exists for that date
**Then** a bottom sheet opens to add a new holiday with name and type fields

**Given** the admin taps a date that already has a holiday
**When** the holiday detail is shown
**Then** the admin can edit the name or type, or delete the holiday (with confirmation dialog)

**FRs covered:** FR28

#### Story 4.2: System-Wide Access

As a System Administrator,
I want unrestricted read-only access to all projects, time entries, and user data across the organization,
So that I can audit, verify, and support any team or project when needed.

**Acceptance Criteria:**

**Given** an authenticated System Administrator
**When** they call `GET /api/v1/admin/projects`
**Then** the API returns 200 with ALL projects (active and inactive) across the organization
**And** each project includes budget, burn rate, and status

**Given** an authenticated System Administrator
**When** they call `GET /api/v1/admin/entries?projectId=X&userId=Y&dateFrom=Z&dateTo=W`
**Then** the API returns 200 with all matching entries across the entire org (unfiltered by PM scope)

**Given** an authenticated System Administrator
**When** they call `GET /api/v1/admin/users`
**Then** the API returns 200 with all users including inactive accounts

**Given** an authenticated System Administrator
**When** they call `GET /api/v1/admin/summary`
**Then** the API returns 200 with org-wide stats: total users, active projects, entries today, pending approvals count

**Given** a non-admin user (Team Member, PM, PMO)
**When** they call any `/api/v1/admin/**` endpoint
**Then** the server returns 403 Forbidden

**Given** the Android admin dashboard screen
**When** the admin opens the Dashboard tab
**Then** summary cards show: Total users, Active projects, Entries today, Pending approvals

**Given** the admin navigates to "All Projects" from the dashboard
**When** the project list loads
**Then** all projects are shown with name, PM, member count, budget vs actual, and status

**Given** the admin navigates to "All Entries"
**When** the entry list loads
**Then** all entries across the org are shown, filterable by user, project, and date range

**FRs covered:** FR29
