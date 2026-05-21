# PWT Project Conventions

This document defines the implementation conventions for the PWT (Project Working Time) application. All code must follow these patterns. Read this **before** generating any code.

---

## Naming Conventions

### Database

| Element | Convention | Example |
|---------|-----------|---------|
| Tables | `snake_case`, plural nouns | `time_entries`, `projects`, `users` |
| Columns | `snake_case`, singular | `entry_id`, `started_at`, `duration_minutes` |
| Primary key | always `id` | `id` |
| Foreign keys | `{singular_table}_id` | `project_id`, `user_id` |
| Timestamps | `created_at`, `updated_at` | `created_at`, `updated_at` |
| Join tables | `{table1}_{table2}` | `project_user` |

### API

| Element | Convention | Example |
|---------|-----------|---------|
| Endpoints | plural nouns, kebab-case | `GET /api/v1/time-entries` |
| Version prefix | `/api/v1/` | Bump only on breaking changes |
| Query params | `camelCase` | `?sortBy=date&sortOrder=desc` |

### Code

| Element | Convention | Example |
|---------|-----------|---------|
| Java classes | PascalCase | `TimeEntryService` |
| Java fields/vars | camelCase | `timeEntry`, `durationMinutes` |
| DTOs | `Request`/`Response` suffix | `TimeEntryRequest`, `TimeEntryResponse` |
| Kotlin | Standard Kotlin conventions | Use Gson `@SerializedName` where JSON keys differ from field names |
| Repositories | Spring Data naming | `TimeEntryRepository` |

---

## API Response Format

Use **direct response** with HTTP status codes — no wrapper envelope.

### Success Responses

| Status | Method | Body |
|--------|--------|------|
| `200` | GET, PUT, PATCH | Resource object |
| `201` | POST | Created resource object |
| `204` | DELETE | No body |

### Error Responses (4xx/5xx)

```json
{
  "status": 400,
  "error": "validation_error",
  "message": "project_id must not be null",
  "timestamp": "2026-05-17T14:30:00Z"
}
```

### Field-level Validation Errors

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

### HTTP Status Code Reference

| Code | Usage |
|------|-------|
| 200 | Successful GET, PUT, PATCH |
| 201 | POST creation |
| 204 | Successful DELETE |
| 400 | Validation errors |
| 401 | Unauthenticated |
| 403 | Forbidden (RBAC violation) |
| 404 | Resource not found |
| 409 | Conflict (e.g., duplicate code, state conflict) |
| 500 | Unexpected error |

---

## Date/Time Format

| Layer | Format | Notes |
|-------|--------|-------|
| Wire (JSON) | ISO 8601 UTC with `Z` suffix | `2026-05-17T14:30:00Z` |
| Java timestamps | `java.time.Instant` | For exact timestamps |
| Java dates | `java.time.LocalDate` | For date-only fields |
| Jackson config | `spring.jackson.time-zone=UTC`, `write-dates-as-timestamps=false` | Application-wide |
| Database | `TIMESTAMP WITH TIME ZONE` | PostgreSQL stores as UTC |
| Android client | Store/transmit UTC | Convert to local timezone only at UI layer |
| Duration | Stored as integer minutes | Computed server-side |

---

## Service Layer Pattern

Every resource follows the same three-layer structure. Business logic **never** lives in controllers or custom repository methods.

```
Controller → Service → Repository
```

### Controller (`@RestController`)

HTTP handling only:
- Parse and validate request parameters
- Route to the appropriate service method
- Return the response

```java
@RestController
@RequestMapping("/api/v1/time-entries")
public class TimeEntryController {
    private final TimeEntryService service;

    @PostMapping
    public ResponseEntity<TimeEntryResponse> create(@Valid @RequestBody TimeEntryRequest request) {
        TimeEntryResponse response = service.create(request);
        return ResponseEntity.status(201).body(response);
    }
}
```

### Service (`@Service`)

All business logic:
- Validation rules and business constraints
- Workflow state transitions (approval, rejection)
- Cross-entity coordination
- Authorization checks delegated to Spring Security `@PreAuthorize`

### Repository (Spring Data JPA `@Repository`)

Data access only:
- Interface extending `JpaRepository`
- Query method definitions
- No custom SQL unless necessary

---

## Role Enum

```java
public enum Role {
    TEAM_MEMBER,
    PM,
    PMO,
    ADMIN
}
```

### Critical Rule: Roles Are Not Mutually Exclusive

PMO Manager can also be assigned as PM on specific projects. Permission checks evaluate **both** the user's role and their project-level assignments.

The system must not treat roles as mutually exclusive. For projects where a PMO Manager is assigned as PM, they see PM-level views (approval queue, team management) alongside their org-wide PMO access.

---

## Canonical Example: Time Entry Flow

The `POST /api/v1/time-entries` endpoint is the canonical reference for all patterns in this document. Every new endpoint should follow this structure.

### Request

```json
POST /api/v1/time-entries
Authorization: Bearer {jwt-token}
Content-Type: application/json

{
  "projectId": 1,
  "entryDate": "2026-05-17",
  "durationMinutes": 480,
  "note": "Worked on API integration"
}
```

### Flow

```
TimeEntryController (@PostMapping)
    → validates @Valid TimeEntryRequest (Jakarta Bean Validation)
    → calls TimeEntryService.create(request)
        → verifies user is assigned to project
        → validates durationMinutes > 0
        → creates TimeEntry entity with status PENDING
        → saves via TimeEntryRepository
        → returns TimeEntryResponse with HTTP 201
    → GlobalExceptionHandler catches any validation/conflict errors
```

### Response (201 Created)

```json
{
  "id": 42,
  "projectId": 1,
  "projectName": "Project Alpha",
  "entryDate": "2026-05-17",
  "durationMinutes": 480,
  "note": "Worked on API integration",
  "status": "PENDING",
  "submissionTimestamp": "2026-05-17T14:30:00Z"
}
```

### Error Responses

```json
// 400 — Validation error
{ "status": 400, "error": "validation_error", "message": "Duration must be greater than 0", "timestamp": "2026-05-17T14:30:00Z" }

// 403 — Not assigned to project
{ "status": 403, "error": "forbidden", "message": "User is not assigned to this project", "timestamp": "2026-05-17T14:30:00Z" }

// 409 — Conflict (e.g., modifying approved entry)
{ "status": 409, "error": "conflict", "message": "Cannot modify an approved entry", "timestamp": "2026-05-17T14:30:00Z" }
```

---

## Error Handling

- **Backend:** Single `@RestControllerAdvice` for all exception handling
- **Custom exceptions:** `ResourceNotFoundException` (→ 404), `ConflictException` (→ 409)
- **Validation:** Jakarta Bean Validation annotations on all request DTOs (`@NotBlank`, `@NotNull`, etc.)
- **Android:** `sealed class Result<T> { Success, Error }` — repositories return `Result`, ViewModels never see raw exceptions

---

## Enforcement

- All AI agent codegen tasks must read this `CONVENTIONS.md` before generating code
- The `POST /api/v1/time-entries` flow above is the canonical example for all patterns
- When a story's acceptance criteria require API changes, the story must include "OpenAPI spec updated for new/modified endpoints"
