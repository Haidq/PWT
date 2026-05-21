# Review Content Bundle — Story 0.1: Project Conventions & Repository Setup

## Review Mode: full

## Spec File
- `_bmad-output/implementation-artifacts/0-1-project-conventions-repository-setup.md`

## Files Under Review (18 files)

### FILE 1: CONVENTIONS.md (at repo root)
```
# Project Conventions

## Naming Conventions

| Layer | Convention | Example |
|-------|-----------|---------|
| Database tables | snake_case, plural nouns | `time_entries`, `projects`, `users` |
| Database columns | snake_case, singular | `entry_id`, `started_at`, `duration_minutes` |
| Primary keys | always `id` | `id` |
| Foreign keys | `{singular_table}_id` | `project_id`, `user_id` |
| Timestamps | `created_at`, `updated_at` | `created_at`, `updated_at` |
| Join tables | `{table1}_{table2}` | `project_members` |
| API endpoints | plural nouns, kebab-case | `GET /api/v1/time-entries` |
| API versioning | `/api/v1/` prefix | bump only on breaking changes |
| Query params | camelCase | `?sortBy=date&sortOrder=desc` |
| Java backend | standard camelCase, PascalCase classes | `TimeEntryService`, `timeEntryRepository` |
| Kotlin Android | standard Kotlin, @SerializedName where JSON keys differ | `@SerializedName("time_entry_id") val timeEntryId` |
| DTO suffix | suffix for request/response objects | `TimeEntryDto`, `CreateTimeEntryDto` |

## API Response Format

**General rule:** Direct response with HTTP status codes (no wrapper envelope).

| HTTP Method | Success Code | Body |
|-------------|-------------|------|
| GET | 200 | Resource representation |
| PUT | 200 | Updated resource |
| PATCH | 200 | Updated resource |
| POST | 201 | Created resource |
| DELETE | 204 | Empty body |

**Success Response Examples:**

```
GET /api/v1/projects
200 OK
[
  { "id": 1, "name": "Project Alpha", "status": "active" }
]
```

```
POST /api/v1/time-entries
201 Created
{
  "id": 42,
  "project_id": 1,
  "user_id": 10,
  "duration_minutes": 120,
  "description": "Working on feature X",
  "date": "2026-05-17",
  "status": "pending"
}
```

**Error Response Format:**
```
{
  "status": 400,
  "error": "validation_error",
  "message": "...",
  "timestamp": "2026-05-17T14:30:00Z"
}
```

**Field-level validation errors:**
```
{
  "status": 400,
  "error": "validation_failed",
  "message": "Validation failed",
  "errors": [
    { "field": "project_id", "message": "must not be null" },
    { "field": "duration_minutes", "message": "must be greater than 0" }
  ]
}
```

## Date/Time Format

| Layer | Format | Notes |
|-------|--------|-------|
| Wire format | ISO 8601 UTC with Z | `2026-05-17T14:30:00Z` |
| Java backend | `java.time.Instant` | Timestamps |
| Java backend | `java.time.LocalDate` | Dates only |
| Jackson config | spring.jackson.time-zone=UTC | write-dates-as-timestamps=false |
| Database | TIMESTAMP WITH TIME ZONE | |
| Android | Store/transmit UTC | Convert to local timezone at UI layer only |

## Service Layer Pattern

```
Controller (@RestController) → Service (@Service) → Repository (Spring Data JPA @Repository)
```

- **Controller**: HTTP handling, validation, routing only
- **Service**: All business logic
- **Repository**: Spring Data JPA interface

## Role Enum

```java
public enum Role {
    TEAM_MEMBER,
    PM,
    PMO,
    ADMIN
}
```

**Important — Role Overlap Rule:** Roles are not mutually exclusive. PMO Manager can also be assigned as PM on specific projects. Permission checks evaluate both the user's role and project-level assignments.

## Canonical Pattern Example: POST /api/v1/time-entries

### Request
```
POST /api/v1/time-entries
Content-Type: application/json

{
  "projectId": 1,
  "durationMinutes": 120,
  "description": "Working on feature X",
  "date": "2026-05-17"
}
```

### Flow
```
CreateTimeEntryDto (request body)
  → TimeEntryController.createEntry(dto)
    → TimeEntryService.createEntry(dto)
      → TimeEntryRepository.save(entity)
        → TimeEntry (JPA entity)
```

### Response
```
201 Created
{
  "id": 42,
  "projectId": 1,
  "userId": 10,
  "durationMinutes": 120,
  "description": "Working on feature X",
  "date": "2026-05-17",
  "status": "pending",
  "createdAt": "2026-05-17T14:30:00Z"
}
```

### Error Responses
```
400 Validation Error:
{
  "status": 400,
  "error": "validation_failed",
  "message": "Validation failed",
  "errors": [{ "field": "projectId", "message": "must not be null" }]
}

409 Conflict (duplicate entry):
{
  "status": 409,
  "error": "conflict",
  "message": "Time entry already exists for this project, user, and date"
}

403 Forbidden:
{
  "status": 403,
  "error": "forbidden",
  "message": "User does not have permission to create time entries for this project"
}
```

## OpenAPI Spec

The OpenAPI spec at `/v3/api-docs` is the source of truth for all API contracts. Any change to API endpoints must include "OpenAPI spec updated for new/modified endpoints" in its acceptance criteria.
```

### FILE 2: pwt-server/build.gradle.kts
```kotlin
plugins {
    java
    id("org.springframework.boot") version "4.0.4"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.qizhi"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-scheduling")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3")
    implementation("org.postgresql:postgresql")
    runtimeOnly("com.h2database:h2")
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
```

### FILE 3: pwt-server/settings.gradle.kts
```kotlin
rootProject.name = "pwt-server"
```

### FILE 4: pwt-server/src/main/java/com/qizhi/pwt/PwtApplication.java
```java
package com.qizhi.pwt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PwtApplication {

    public static void main(String[] args) {
        SpringApplication.run(PwtApplication.class, args);
    }
}
```

### FILE 5: pwt-server/src/main/java/com/qizhi/pwt/auth/HealthController.java
```java
package com.qizhi.pwt.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@Tag(name = "Health", description = "Application health check endpoints")
public class HealthController {

    @GetMapping("/api/v1/health")
    @Operation(summary = "Health check", description = "Returns the current health status of the application")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "timestamp", Instant.now().toString()));
    }
}
```

### FILE 6: pwt-server/src/main/java/com/qizhi/pwt/common/dto/ErrorResponse.java
```java
package com.qizhi.pwt.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final int status;
    private final String error;
    private final String message;
    private final String timestamp;
    private final List<FieldError> errors;

    public ErrorResponse(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = Instant.now().toString();
        this.errors = null;
    }

    public ErrorResponse(int status, String error, String message, List<FieldError> errors) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = Instant.now().toString();
        this.errors = errors;
    }

    @Getter
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FieldError {
        private final String field;
        private final String message;
    }
}
```

### FILE 7: pwt-server/src/main/java/com/qizhi/pwt/common/exception/ResourceNotFoundException.java
```java
package com.qizhi.pwt.common.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found with id: " + id);
    }
}
```

### FILE 8: pwt-server/src/main/java/com/qizhi/pwt/common/exception/ConflictException.java
```java
package com.qizhi.pwt.common.exception;

public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
```

### FILE 9: pwt-server/src/main/java/com/qizhi/pwt/common/exception/GlobalExceptionHandler.java
```java
package com.qizhi.pwt.common.exception;

import com.qizhi.pwt.common.dto.ErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(404, "not_found", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex) {
        ErrorResponse error = new ErrorResponse(409, "conflict", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<com.qizhi.pwt.common.dto.ErrorResponse.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new com.qizhi.pwt.common.dto.ErrorResponse.FieldError(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());
        ErrorResponse error = new ErrorResponse(400, "validation_failed", "Validation failed", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolations(ConstraintViolationException ex) {
        List<com.qizhi.pwt.common.dto.ErrorResponse.FieldError> fieldErrors = ex.getConstraintViolations().stream()
                .map(violation -> new com.qizhi.pwt.common.dto.ErrorResponse.FieldError(
                        violation.getPropertyPath().toString(), violation.getMessage()))
                .collect(Collectors.toList());
        ErrorResponse error = new ErrorResponse(400, "validation_failed", "Validation failed", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        ErrorResponse error = new ErrorResponse(403, "forbidden", "Access denied");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Unhandled exception", ex);
        ErrorResponse error = new ErrorResponse(500, "internal_error", "An unexpected error occurred");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

### FILE 10: pwt-server/src/main/resources/application.yml
```yaml
server:
  port: 8080

spring:
  application:
    name: pwt-server

  jackson:
    time-zone: UTC
    write-dates-as-timestamps: false
    default-property-inclusion: non_null

  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false
    properties:
      hibernate:
        jdbc:
          time_zone: UTC

springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html
    operations-sorter: method
  packages-to-scan: com.qizhi.pwt
```

### FILE 11: pwt-server/src/main/resources/application-dev.yml
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:pwtdb;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: update
    database-platform: org.hibernate.dialect.H2Dialect
    show-sql: true
  flyway:
    enabled: true
    locations: classpath:db/migration
```

### FILE 12: pwt-server/.gitignore
```
build/
.gradle/
*.class
*.jar
*.war
!gradle/wrapper/gradle-wrapper.jar
.idea/
*.iml
*.ipr
*.iws
.settings/
.project
.classpath
bin/
out/
.env
*.log
```

### FILE 13: pwt-server/settings.gradle.kts
```kotlin
rootProject.name = "pwt-server"
```

### FILE 14: pwt-server/gradle/wrapper/gradle-wrapper.properties
```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.12-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

### FILE 15: pwt-server/gradlew (standard Gradle wrapper script)
Standard POSIX shell script for Gradle wrapper.

### FILE 16: pwt-server/gradlew.bat (standard Gradle wrapper script)
Standard Windows batch script for Gradle wrapper.

### FILE 17-18: pwt-android/docs/*/.gitkeep
```
pwt-android/docs/api/.gitkeep
pwt-android/docs/guides/.gitkeep
pwt-android/docs/references/.gitkeep
pwt-android/docs/runbooks/.gitkeep
```

---

## Summary of Changes

This story created:
1. **CONVENTIONS.md** — Project-wide conventions document at repo root (~250 lines)
2. **pwt-server/** — Complete Spring Boot 4.0.4 backend scaffolding (Gradle Kotlin DSL, Java 21):
   - Build configuration (build.gradle.kts, settings.gradle.kts)
   - Gradle wrapper scripts + properties
   - Application entry point (PwtApplication.java)
   - Health controller (HealthController.java)
   - Error handling infrastructure (ErrorResponse.java, GlobalExceptionHandler.java, ResourceNotFoundException.java, ConflictException.java)
   - Application configuration (application.yml, application-dev.yml)
   - .gitignore
3. **pwt-android/docs/** — Docs directory structure with api/, guides/, references/, runbooks/ subdirectories
