# Deferred Work

## Deferred from: code review of 0-0-design-system-foundation (2026-05-17)

- EmptyState uses hardcoded 0.6 alpha on icon tint — decorative-element enhancement, not addressing contrast variation across surfaces
- `isTouchExplorationEnabled` is an unreliable screen-reader proxy — broader AT detection beyond current scope
- `minTouchTarget` does not enforce contentDescription requirement — callers are responsible for semantics labeling
- Pull-to-refresh wraps experimental API with no fallback — standard Compose practice, will track API deprecations
- Submitted status color (#9E9E9E) conveys disabled rather than active state — design-system refinement for future iteration
- No 200% font-size scaling unit tests — requires Compose UI test infrastructure not currently available
- Edge Case Hunter layer returned incomplete results — partial review coverage from path analysis layer

## Deferred from: code review of 1-1-login-authentication (2026-05-17)

- JWT secret in application.yml — Dev-only value; env var override documented in spec
- No ProGuard rules for release builds — Release build concern outside story scope
- Hard-coded Android base URL — Dev config; production setup in Story 1.4

## Deferred from: code review of 2-1-team-assignment-project-visibility (2026-05-17)

- `@PrePersist` timestamp issue [ProjectMember.java:32-35] — pre-existing pattern, works for current use case
- No pagination on member queries — pre-existing limitation across all repositories
- Hardcoded `"active"` status string — pre-existing pattern consistent across project
- `AddMemberRequest` has no `roleInProject` field — intentional design, all new members are TEAM_MEMBER
- `getMyProjects` fetches all memberships then filters inactive — pre-existing minor inefficiency

## Deferred from: code review of 4-1-holiday-calendar-management (2026-05-19)

- HomeScreen snackbar events dropped [HomeScreen.kt] — Pre-existing issue, not part of this story
- Missing roundToInt import [HomeScreen.kt] — Pre-existing issue, not part of this story
- N+1 queries in NotificationScheduler — Pre-existing architectural issue
- No @Version optimistic locking on Holiday entity — Cross-cutting concern, not specific to this story

## Deferred from: code review of 4-2-system-wide-access (2026-05-19)

- Tests bypass @PreAuthorize — All controller tests use standalone MockMvc without security filter; consistent with project-wide test pattern
- No pagination on admin list endpoints — ACs don't require pagination; potential future enhancement
- ShimmerCard placeholder without animation — Explicitly marked as placeholder; production polish item
- userId/userName set via setters — Constructor pattern with many params; acceptable trade-off
- Potential NPE on user.getDepartment() — Edge case; unlikely per DB constraints
- AdminEntriesScreen uses CircularProgressIndicator instead of shimmer — Minor UX consistency issue
- AdminRepository.getAllUsers() uses regular endpoint — Pre-existing in user management; not part of this story
