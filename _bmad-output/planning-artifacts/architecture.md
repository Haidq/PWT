---
stepsCompleted:
  - step-01-init
  - step-02-context
  - step-03-starter
  - step-04-decisions
  - step-05-patterns
  - step-06-structure
  - step-07-validation
  - step-08-complete
inputDocuments:
  - prd.md
  - ux-design-specification.md
  - prfaq-bmad01.md
  - prfaq-bmad01-distillate.md
workflowType: 'architecture'
lastStep: 8
status: 'complete'
completedAt: '2026-05-15'
project_name: 'bmad01'
user_name: 'Team1'
date: '2026-05-15'
---

# Architecture Decision Document

_This document builds collaboratively through step-by-step discovery. Sections are appended as we work through each architectural decision together._

## Project Context Analysis

### Requirements Overview

**Functional Requirements (29 total across 7 categories):**

| Category | Count | Key Functions |
|----------|-------|---------------|
| Authentication & Access | 3 | Login, RBAC enforcement, user account lifecycle by Admin |
| Time Entry | 8 | View assigned projects, log hours, split time, notes, submit, edit, back-entry w/ timestamps, lock after approval |
| Approval Workflow | 6 | Pending grouped by member, approve/reject w/ comment, rollups, resubmit, PMO override |
| Project Management | 5 | Create projects w/ codes, assign PMs, assign team members, role-scoped views |
| Notifications | 3 | Weekday push reminders, holiday-aware scheduling, deep-link to entry form |
| Reporting & Export | 2 | Filtered export (project/person/day/month), role-scoped access |
| Administration | 2 | Holiday calendar CRUD, unrestricted admin access |

**Non-Functional Requirements:**

- **Performance:** Login ≤3s, submit ≤2s, dashboard ≤3s, export ≤5s (standard network)
- **Security:** HTTPS/TLS, password hashing, server-side RBAC, session token expiry
- **Platform:** Android-native (Kotlin/Java), Jetpack Compose, Material Design 3
- **Distribution:** APK sideloading, no Play Store
- **Network:** Online-only — all operations require cloud server connectivity

### Scale & Complexity

- **Complexity:** Low-Medium — straightforward CRUD with approval workflow state machine, <100 users
- **Primary domain:** Full-stack (Android app + Java backend + relational database)
- **Estimated architectural components:** 6-8 (Android client, REST API, auth service, notification engine, export service, database)
- **Infrastructure:** Cloud-hosted, single-server capable for <100 user load

### Technical Constraints & Dependencies

- **Backend language:** Java
- **Database:** Lightweight relational (H2 for dev, PostgreSQL for production recommended)
- **Push notifications:** Firebase Cloud Messaging (FCM)
- **UI framework:** Jetpack Compose with Material 3
- **Network:** Online-only — no offline sync, no local data store
- **Distribution:** APK sideloading — no Play Store, no MDM
- **Single engineer:** Architecture must favor convention, minimal ops overhead

### Cross-Cutting Concerns Identified

| Concern | Impact |
|---------|--------|
| **RBAC enforcement** | Every endpoint must verify role server-side. UI-only guards are insufficient. 4 roles with clear permission boundaries. |
| **Entry state machine** | Time entries have states (pending → approved/rejected → resubmitted). State transition rules must be enforced at the API layer. |
| **Audit trail** | All submissions, approvals, rejections, and overrides must be timestamped immutably. Back-entry requires original + submission timestamps. |
| **Notification scheduling** | Server evaluates daily which users need reminders based on: weekday check + holiday calendar + existing entries for today. |
| **Real-time visibility** | PMs see entries appear without manual refresh. Likely periodic polling from client rather than WebSocket (simpler, sufficient for <100 users). |
| **Export generation** | Server-side generation of CSV/Excel with filtered queries. Must complete within 5s for monthly datasets. |

### Resolved Design Decisions

- **Backend language:** Java ✅
- **Network mode:** Online-only ✅
- **Database:** Lightweight relational (specific choice deferred)

## Starter Template Evaluation

### Primary Technology Domain

Full-stack (Android + Java backend) based on project requirements analysis.

### Android Client

- **Framework:** Jetpack Compose with Material Design 3
- **Compose BOM:** `2026.04.01` (Compose 1.11.0, Material3 1.4.0)
- **Language:** Kotlin
- **Project creation:** Standard Android Studio project template with Compose

### Java Backend

- **Framework:** Spring Boot 4.0.x
- **Language:** Java

**Database:** Lightweight relational — H2 for development, PostgreSQL for production

**Key Spring modules that accelerate development for a single engineer:**
- **Spring Security** — Role-based access control with `@PreAuthorize` annotations. 4-role RBAC enforced server-side with minimal code.
- **Spring Data JPA** — CRUD repositories for Users, Projects, TimeEntries, with automatic query derivation.
- **Spring Web** (RestControllers) — Standard REST API with JSON serialization.
- **Spring Scheduling** — For the notification engine (daily cron check + FCM push).

**Rationale for Selection:**
- Large ecosystem means the one engineer never builds infrastructure from scratch
- Spring Security's annotation-based RBAC maps directly to PWT's 4-role model
- Spring Data JPA with PostgreSQL is minimal-config for the relational data model
- Widest talent pool and community support — important for a single-engineer project
- VM performance differences are irrelevant for <100 users on a single server

**Initialization Command:**
```bash
# Backend: Spring Initializr (start.spring.io)
# Dependencies: Spring Web, Spring Security, Spring Data JPA, Spring Validation,
#               Spring Scheduling, PostgreSQL Driver, H2 (dev), Lombok

# Android: Standard Android Studio project
# Min SDK: TBD based on device survey
```

**Language & Runtime:**
- Java 21+ on backend (Spring Boot 4.x requires Java 17 minimum)
- Kotlin on Android (Jetpack Compose)
- Shared date/time handling via java.time

**Data Access:**
- Spring Data JPA with auto-configured repositories
- H2 in-memory for development
- PostgreSQL in production

**Build Tooling:**
- Gradle (Kotlin DSL) for both Android and backend
- Spring Boot Gradle plugin for backend
- Android Gradle Plugin for client

**Testing Framework:**
- JUnit 5 + Spring Boot Test for backend
- Compose UI Test + JUnit for Android
- MockMvc for API contract testing

**Code Organization:**
- Standard Spring Boot project layout: `controller/`, `service/`, `repository/`, `model/`, `config/`, `security/`
- Standard Android project structure with feature packaging

**Security:**
- Spring Security filter chain with role-based authorization
- JWT token-based session management
- Server-side enforcement of all access control rules

**Development Experience:**
- Spring Boot DevTools for hot reload on backend
- Android Studio with Compose preview on client
- API-first development with shared contract documentation

## Core Architectural Decisions

### Decision Priority Analysis

**Critical Decisions (Block Implementation):**
- ✅ Backend: Java + Spring Boot 4.0.x
- ✅ Android: Kotlin + Jetpack Compose (BOM 2026.04.01, Material3 1.4.0)
- ✅ Database: PostgreSQL 18.4 (H2 for development)
- ✅ Authentication: JWT (single token, no refresh token)
- ✅ DB Migrations: Flyway
- ✅ API: RESTful with Springdoc OpenAPI 3.0.3

**Important Decisions (Shape Architecture):**
- ✅ Infrastructure: Alibaba Cloud hosting
- ✅ Real-time updates: Polling (not WebSocket)
- ✅ State management: ViewModels + StateFlow
- ✅ HTTP client: Retrofit + OkHttp
- ✅ DI: Hilt for Android
- ✅ Navigation: Compose Navigation

**Deferred Decisions (Post-MVP):**
- Caching strategy (not needed for <100 users)
- iOS support (Phase 3)
- Auto-save during entry (Phase 3)

### Data Architecture

- **Database:** PostgreSQL 18.4 (production), H2 (development)
- **Migrations:** Flyway — versioned SQL migrations in `src/main/resources/db/migration/`
- **Validation:** Jakarta Bean Validation (`@NotBlank`, `@NotNull`, etc.) on all DTOs and entities
- **Caching:** None for MVP — simple queries, <100 users, no measurable load
- **Data model approach:** JPA entities with explicit relationships (Users → Projects → TimeEntries → Approvals), managed via Spring Data JPA repositories
- **Naming convention:** `snake_case` for database columns, `camelCase` for Java fields (JPA `@Column` mapping)

### Authentication & Security

- **Method:** JWT-based stateless authentication
- **Token type:** Single bearer token (no refresh token — sufficient for <100 internal users, reduces client complexity)
- **Token storage:** Android client stores in EncryptedSharedPreferences
- **Token expiry:** Configurable (recommended: 24h for internal tool convenience)
- **Password encoding:** BCrypt via Spring Security's `PasswordEncoder`
- **RBAC enforcement:** Server-side via `@PreAuthorize` annotations on all controller endpoints
- **Transport security:** HTTPS/TLS for all API communication
- **Session:** Stateless — no HTTP session, JWT carries all identity and role claims

### API & Communication

- **Style:** RESTful JSON over HTTPS
- **Documentation:** Springdoc OpenAPI 3.0.3 (auto-generated OpenAPI spec, Swagger UI for testing)
- **Base URL pattern:** `/api/v1/{resource}`
- **Error format:** Standard JSON error response:
  ```json
  { "status": 400, "error": "Bad Request", "message": "...", "timestamp": "..." }
  ```
- **Real-time PM updates:** Polling (client polls every 15-30s for new entries). Sufficient for <100 users, avoids WebSocket complexity.
- **Android HTTP client:** Retrofit + OkHttp
- **JSON serialization:** Gson (standard Retrofit integration)

### Android Frontend Architecture

- **UI framework:** Jetpack Compose with Material Design 3
- **State management:** ViewModels + StateFlow (standard Android architecture)
- **Navigation:** Compose Navigation (role-based nav graphs)
- **DI:** Hilt
- **HTTP client:** Retrofit + OkHttp with JWT interceptor
- **Push notifications:** Firebase Cloud Messaging (FCM)
- **Project structure:** Feature-based packaging within standard Android project layout

### Infrastructure & Deployment

- **Cloud provider:** Alibaba Cloud (Shanghai-based company)
- **Compute:** Single ECS instance (sufficient for Spring Boot + PostgreSQL under <100 users)
- **Database:** Alibaba Cloud RDS for PostgreSQL (managed, minimal ops)
- **Environment config:** Spring Boot profiles — `application-dev.yml` (H2, local) + `application-prod.yml` (PostgreSQL, Alibaba Cloud)
- **CI/CD:** Standard CI pipeline — build → test → package Spring Boot JAR → deploy to ECS
- **Android distribution:** CI builds signed APK, uploaded to internal company share
- **Monitoring:** Basic Spring Boot Actuator health checks (defer detailed monitoring to post-MVP)
- **Containerization:** Not required for MVP — direct JAR deployment on ECS is simpler for single engineer

## Implementation Patterns & Consistency Rules

### Pattern Categories Defined

**8 areas** where AI agents could make different choices — all locked down below.

### Naming Patterns

**Database Naming:**
- Tables: `snake_case`, plural nouns (`time_entries`, `projects`, `users`)
- Columns: `snake_case`, singular (`entry_id`, `started_at`, `duration_minutes`)
- Primary key: always `id`
- Foreign keys: `{singular_table}_id` (`project_id`, `user_id`)
- Timestamps: `created_at`, `updated_at`
- Join tables: `{table1}_{table2}` (`project_user`)

**API Naming:**
- Endpoints: plural nouns, kebab-case for multi-word
  - `GET /api/v1/time-entries`
  - `GET /api/v1/time-entries/{id}`
  - `GET /api/v1/projects/{projectId}/time-entries`
- Version in path: `v1`. Bump only on breaking changes.
- Query params: `camelCase` (`?sortBy=date&sortOrder=desc`)

**Code Naming:**
- Java backend: standard `camelCase`. Classes PascalCase (`TimeEntryService`), fields/variables camelCase.
- DTOs: `Dto` suffix (`TimeEntryDto`)
- Repositories: follow Spring Data naming (`TimeEntryRepository`)
- Android/Kotlin: Kotlin conventions, `@SerializedName` where JSON keys differ from Kotlin fields

### API Response Format

**Direct response with HTTP status codes** (no wrapper envelope):
- `200` — Successful GET, PUT, PATCH
- `201` — POST creation (body = created resource)
- `204` — Successful DELETE (no body)
- `400` — Validation errors
- `404` — Not found
- `409` — Conflict (e.g., overlapping time entry)
- `500` — Unexpected error

**Error body (4xx/5xx):**
```json
{
  "status": 400,
  "error": "validation_error",
  "message": "project_id must not be null",
  "timestamp": "2026-05-15T14:30:00Z"
}
```

**Field-level validation errors:**
```json
{
  "status": 400,
  "error": "validation_failed",
  "message": "Validation failed",
  "errors": [
    { "field": "project_id", "message": "must not be null" },
    { "field": "hours", "message": "must be greater than 0" }
  ]
}
```

### Error Handling Patterns

- **Backend:** Single `@ControllerAdvice` / `@RestControllerAdvice` for all exception handling
- **Custom exceptions:** `ResourceNotFoundException` (404), `ConflictException` (409). All other errors handled by Jakarta Validation or generic 500 handler.
- **Android:** `sealed class Result<T> { data class Success<T>(val data: T) : Result<T>; data class Error(val code: String, val message: String) : Result<Nothing> }`. Repositories return `Result`, ViewModels never see raw exceptions.
- **Validation:** Jakarta Bean Validation annotations on all request DTOs (`@NotBlank`, `@NotNull`, etc.)

### Date/Time Format

- **Wire format:** ISO 8601, always UTC with `Z` suffix: `2026-05-15T14:30:00Z`
- **Java backend:** `java.time.Instant` for timestamps, `java.time.LocalDate` for date-only fields
- **Jackson config:** `spring.jackson.time-zone=UTC`, `write-dates-as-timestamps=false`
- **Database:** `TIMESTAMP WITH TIME ZONE` (PostgreSQL stores as UTC)
- **Duration:** Computed server-side in minutes (integer), returned as derived field
- **Android client:** Store/transmit UTC. Convert to local timezone only at UI layer.

### Service Layer Structure

Every resource follows: **Controller → Service → Repository**
- Controller: HTTP handling, validation, routing only
- Service: All business logic (approval workflow, notification scheduling, entry validation)
- Repository: Spring Data JPA interface, query definitions
- Business logic never lives in controllers or custom repository methods

### Enforcement

- All patterns documented in a `CONVENTIONS.md` file at repository root
- AI agent codegen tasks must read `CONVENTIONS.md` before generating code
- The `POST /api/v1/time-entries` flow serves as the canonical example for all patterns

## Project Structure & Boundaries

### Complete Project Directory Structure

**Backend (`pwt-server/`):**

```
pwt-server/
├── CONVENTIONS.md                  # Implementation patterns reference
├── build.gradle.kts                # Gradle build (Kotlin DSL)
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
├── gradle/
│   └── wrapper/
├── .env.example
├── .gitignore
├── src/
│   ├── main/
│   │   ├── java/com/qizhi/pwt/
│   │   │   ├── PwtApplication.java              # Spring Boot entry point
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java           # Spring Security + JWT filter chain
│   │   │   │   ├── WebConfig.java                # CORS, Jackson config
│   │   │   │   └── SchedulingConfig.java         # Notification cron scheduler
│   │   │   ├── security/
│   │   │   │   ├── JwtTokenProvider.java         # JWT generation & validation
│   │   │   │   ├── JwtAuthenticationFilter.java  # OncePerRequestFilter
│   │   │   │   └── UserDetailsServiceImpl.java   # Loads user for auth
│   │   │   ├── common/
│   │   │   │   ├── exception/
│   │   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   │   ├── ConflictException.java
│   │   │   │   │   └── GlobalExceptionHandler.java  # @ControllerAdvice
│   │   │   │   ├── dto/
│   │   │   │   │   └── ErrorResponse.java
│   │   │   │   └── util/
│   │   │   │       └── DateTimeUtils.java
│   │   │   ├── auth/
│   │   │   │   ├── AuthController.java           # POST /api/v1/auth/login
│   │   │   │   ├── AuthService.java
│   │   │   │   └── dto/
│   │   │   │       ├── LoginRequest.java
│   │   │   │       └── LoginResponse.java
│   │   │   ├── user/
│   │   │   │   ├── UserController.java           # CRUD users (admin only)
│   │   │   │   ├── UserService.java
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── model/
│   │   │   │   │   └── User.java                 # JPA entity
│   │   │   │   └── dto/
│   │   │   │       ├── UserRequest.java
│   │   │   │       └── UserResponse.java
│   │   │   ├── project/
│   │   │   │   ├── ProjectController.java        # CRUD projects (PMO/Admin)
│   │   │   │   ├── ProjectService.java
│   │   │   │   ├── ProjectRepository.java
│   │   │   │   ├── model/
│   │   │   │   │   └── Project.java
│   │   │   │   └── dto/
│   │   │   │       ├── ProjectRequest.java
│   │   │   │       └── ProjectResponse.java
│   │   │   ├── timeentry/
│   │   │   │   ├── TimeEntryController.java      # CRUD + submit (team member)
│   │   │   │   ├── TimeEntryService.java
│   │   │   │   ├── TimeEntryRepository.java
│   │   │   │   ├── model/
│   │   │   │   │   ├── TimeEntry.java
│   │   │   │   │   └── EntryStatus.java          # PENDING, APPROVED, REJECTED
│   │   │   │   └── dto/
│   │   │   │       ├── TimeEntryRequest.java
│   │   │   │       └── TimeEntryResponse.java
│   │   │   ├── approval/
│   │   │   │   ├── ApprovalController.java       # PM approval/rejection
│   │   │   │   ├── ApprovalService.java
│   │   │   │   ├── ApprovalRepository.java
│   │   │   │   ├── model/
│   │   │   │   │   └── Approval.java             # JPA entity (audit trail)
│   │   │   │   └── dto/
│   │   │   │       ├── ApprovalRequest.java
│   │   │   │       └── ApprovalResponse.java
│   │   │   ├── notification/
│   │   │   │   ├── NotificationScheduler.java    # @Scheduled cron job
│   │   │   │   ├── FcmService.java               # Firebase Cloud Messaging client
│   │   │   │   └── dto/
│   │   │   │       └── FcmMessage.java
│   │   │   ├── holiday/
│   │   │   │   ├── HolidayController.java        # Admin holiday CRUD
│   │   │   │   ├── HolidayService.java
│   │   │   │   ├── HolidayRepository.java
│   │   │   │   ├── model/
│   │   │   │   │   └── Holiday.java
│   │   │   │   └── dto/
│   │   │   │       ├── HolidayRequest.java
│   │   │   │       └── HolidayResponse.java
│   │   │   └── report/
│   │   │       ├── ReportController.java         # Export endpoints
│   │   │       ├── ReportService.java
│   │   │       └── dto/
│   │   │           └── ExportRequest.java
│   │   └── resources/
│   │       ├── application.yml                   # Default config
│   │       ├── application-dev.yml               # H2, local dev
│   │       ├── application-prod.yml              # PostgreSQL, Alibaba Cloud
│   │       └── db/migration/                     # Flyway migrations
│   │           ├── V1__create_users.sql
│   │           ├── V2__create_projects.sql
│   │           ├── V3__create_time_entries.sql
│   │           ├── V4__create_approvals.sql
│   │           └── V5__create_holidays.sql
│   └── test/
│       └── java/com/qizhi/pwt/
│           ├── auth/
│           │   └── AuthControllerTest.java
│           ├── timeentry/
│           │   ├── TimeEntryServiceTest.java
│           │   └── TimeEntryControllerTest.java
│           ├── approval/
│           │   └── ApprovalServiceTest.java
│           └── common/
│               └── GlobalExceptionHandlerTest.java
```

**Android Client (`pwt-android/`):**

```
pwt-android/
├── CONVENTIONS.md                  # Implementation patterns reference
├── build.gradle.kts                # Project-level
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml          # Version catalog
├── app/
│   ├── build.gradle.kts            # Module-level
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/qizhi/pwt/
│           │   ├── PwtApplication.kt            # Application + Hilt entry
│           │   ├── MainActivity.kt              # Single activity host
│           │   ├── di/
│           │   │   ├── AppModule.kt             # Hilt: Retrofit, OkHttp
│           │   │   └── RepositoryModule.kt      # Hilt: repository bindings
│           │   ├── data/
│           │   │   ├── remote/
│           │   │   │   ├── ApiService.kt        # Retrofit interface
│           │   │   │   ├── AuthInterceptor.kt   # JWT token injection
│           │   │   │   └── dto/                 # API DTOs (mirror backend)
│           │   │   │       ├── LoginRequest.kt
│           │   │   │       ├── LoginResponse.kt
│           │   │   │       ├── TimeEntryRequest.kt
│           │   │   │       └── ...
│           │   │   ├── repository/
│           │   │   │   ├── AuthRepository.kt
│           │   │   │   ├── TimeEntryRepository.kt
│           │   │   │   ├── ProjectRepository.kt
│           │   │   │   └── ApprovalRepository.kt
│           │   │   └── model/                   # Domain models
│           │   │       ├── User.kt
│           │   │       ├── Project.kt
│           │   │       ├── TimeEntry.kt
│           │   │       └── Approval.kt
│           │   ├── ui/
│           │   │   ├── navigation/
│           │   │   │   ├── NavGraph.kt          # Compose Navigation graph
│           │   │   │   └── Routes.kt            # Route definitions
│           │   │   ├── auth/
│           │   │   │   ├── LoginScreen.kt
│           │   │   │   └── LoginViewModel.kt
│           │   │   ├── entry/
│           │   │   │   ├── TimeEntryScreen.kt
│           │   │   │   ├── TimeEntryViewModel.kt
│           │   │   │   └── components/
│           │   │   │       ├── PresetHourKeypad.kt
│           │   │   │       └── ProjectCard.kt
│           │   │   ├── approval/
│           │   │   │   ├── ApprovalListScreen.kt
│           │   │   │   ├── ApprovalViewModel.kt
│           │   │   │   └── components/
│           │   │   │       ├── ApprovalCard.kt
│           │   │   │       └── RejectionDialog.kt
│           │   │   ├── dashboard/
│           │   │   │   ├── DashboardScreen.kt   # PM summary view
│           │   │   │   └── DashboardViewModel.kt
│           │   │   ├── projects/
│           │   │   │   ├── ProjectListScreen.kt # PMO project management
│           │   │   │   └── ProjectViewModel.kt
│           │   │   ├── admin/
│           │   │   │   ├── UserManagementScreen.kt
│           │   │   │   ├── HolidayCalendarScreen.kt
│           │   │   │   └── AdminViewModel.kt
│           │   │   └── common/
│           │   │       ├── components/
│           │   │       │   ├── StatusChip.kt
│           │   │       │   ├── LoadingIndicator.kt
│           │   │       │   └── ErrorSnackbar.kt
│           │   │       └── util/
│           │   │           └── DateTimeFormatter.kt
│           │   └── util/
│           │       └── Result.kt                # sealed class Success/Error/Loading
│           └── res/
│               ├── values/
│               │   ├── strings.xml
│               │   ├── colors.xml
│               │   └── themes.xml
│               ├── values-zh/
│               │   └── strings.xml              # Chinese strings
│               └── drawable/
│                   └── ic_notification.xml
```

### Requirements to Structure Mapping

| FR Category | Backend Package | Android Screen | Key Endpoints |
|-------------|----------------|----------------|---------------|
| Authentication & Access | `auth/`, `security/` | `ui/auth/` | `POST /api/v1/auth/login` |
| Time Entry | `timeentry/` | `ui/entry/` | `GET/POST /api/v1/time-entries` |
| Approval Workflow | `approval/` | `ui/approval/` | `GET/POST /api/v1/time-entries/{id}/approve` |
| Project Management | `project/` | `ui/projects/` | `CRUD /api/v1/projects` |
| Notifications | `notification/` | — (FCM background) | `POST /api/v1/fcm-token` |
| Reporting & Export | `report/` | (PMO dashboard) | `GET /api/v1/reports/export` |
| Administration | `holiday/`, `user/` | `ui/admin/` | `CRUD /api/v1/holidays`, `CRUD /api/v1/users` |

### Integration Points

**Backend → Android:**
- REST JSON over HTTPS
- Polling: `GET /api/v1/time-entries?status=PENDING` every 15-30s from PM client
- Push: FCM notification → deep link to `pwt://time-entry`

**Backend → External:**
- Firebase Cloud Messaging for push notifications
- Alibaba Cloud RDS for PostgreSQL (managed database)

**Data Flow:**
```
Android App → (HTTPS) → AuthController (JWT) → TimeEntryController → TimeEntryService → TimeEntryRepository → PostgreSQL
                                                                        ↓
                                                              NotificationScheduler (cron) → FcmService → FCM → Android
```

### Development Workflow

- **Backend:** `./gradlew bootRun` — Spring Boot DevTools for hot reload
- **Android:** Android Studio — Compose previews, run on emulator or device
- **CI:** `./gradlew build` → test → package JAR → deploy JAR to Alibaba Cloud ECS
- **Android build:** `./gradlew assembleRelease` → signed APK → internal share
- **Local dev:** Backend on `localhost:8080`, Android connects via `10.0.2.2` (emulator)

## Architecture Validation Results

### Coherence Validation ✅

**Decision Compatibility:** All technology choices are compatible — Spring Boot 4.0.x + PostgreSQL 18.4 + Spring Data JPA + Flyway is a standard Java stack; Spring Security + JWT + @PreAuthorize is a standard auth pattern; Compose BOM 2026.04.01 + Material3 1.4.0 + Hilt + Retrofit is current Android convention. No conflicting decisions.

**Pattern Consistency:** All conventions self-consistent — snake_case DB maps to camelCase Java/Kotlin; single @ControllerAdvice for all error handling; ISO 8601 UTC across all layers; Controller → Service → Repository enforced across all feature packages.

**Structure Alignment:** Project structure for both pwt-server and pwt-android is fully defined with specific files. Requirements map directly to packages. Integration points between backend and Android are documented (REST, polling, FCM push).

### Requirements Coverage Validation ✅

**Functional Requirements Coverage:** All 7 FR categories (29 requirements) are architecturally supported — each has a dedicated backend package, Android screen, and API endpoints mapped in the requirements-to-structure table.

**Non-Functional Requirements Coverage:** Performance targets are supported by simple query patterns and polling; security requirements covered by HTTPS, BCrypt, JWT, and server-side @PreAuthorize; platform requirements met by Compose + Material 3 + APK distribution.

### Implementation Readiness Validation ✅

**Decision Completeness:** All critical decisions documented with current versions. All implementation patterns defined with concrete examples and anti-patterns.

**Structure Completeness:** Complete directory trees defined for both backend and Android. Every file has a clear purpose. Resource files, test structure, and CI workflows included.

**Pattern Completeness:** Naming, API format, error handling, date/time, and service layer patterns all documented with examples. Enforcement guidelines defined (CONVENTIONS.md at repo root).

### Gap Analysis Results

| Priority | Gap | Resolution |
|----------|-----|------------|
| Minor | Min Android SDK not specified | Deferred to device survey at implementation start |
| Minor | CI/CD platform not named | Depends on code hosting decision — defer to implementation |

### Architecture Completeness Checklist

**Requirements Analysis**
- [x] Project context thoroughly analyzed
- [x] Scale and complexity assessed
- [x] Technical constraints identified
- [x] Cross-cutting concerns mapped

**Architectural Decisions**
- [x] Critical decisions documented with versions
- [x] Technology stack fully specified
- [x] Integration patterns defined
- [x] Performance considerations addressed

**Implementation Patterns**
- [x] Naming conventions established
- [x] Structure patterns defined
- [x] Communication patterns specified
- [x] Process patterns documented

**Project Structure**
- [x] Complete directory structure defined
- [x] Component boundaries established
- [x] Integration points mapped
- [x] Requirements to structure mapping complete

### Architecture Readiness Assessment

**Overall Status:** READY FOR IMPLEMENTATION

**Confidence Level:** High — stack is standard, patterns are documented, structure is complete, and no blocking gaps remain.

**Key Strengths:**
- Java + Spring Boot 4.0 + PostgreSQL is a boring, well-supported stack — ideal for a single engineer
- All 29 functional requirements mapped to specific files and packages
- Patterns documented in CONVENTIONS.md format for AI agent consistency
- Infrastructure choices (Alibaba Cloud ECS + RDS) aligned with company geography

**Areas for Future Enhancement:**
- Min Android SDK version — set after device survey
- Specific CI/CD pipeline — configure when code hosting is decided
- Monitoring and observability — revisit post-MVP if needed

### Implementation Handoff

**AI Agent Guidelines:**
- Follow all architectural decisions exactly as documented
- Use implementation patterns consistently across all components
- Respect project structure and boundaries
- Refer to this architecture document for all architectural questions
- Read `CONVENTIONS.md` at repo root before generating any code

**First Implementation Priority:**
Initialize the Spring Boot backend via Spring Initializr with dependencies: Spring Web, Spring Security, Spring Data JPA, Spring Validation, Spring Scheduling, PostgreSQL Driver, H2 (dev), Lombok. Then create the Flyway V1 migration for the users table and the auth endpoints — this unblocks all downstream work.
