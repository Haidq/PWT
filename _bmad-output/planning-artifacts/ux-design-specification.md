---
stepsCompleted:
  - step-01-init
  - step-02-discovery
  - step-03-core-experience
  - step-04-emotional-response
  - step-05-inspiration
  - step-06-design-system
  - step-07-defining-experience
  - step-08-visual-foundation
  - step-09-design-directions
  - step-10-user-journeys
  - step-11-component-strategy
  - step-12-ux-patterns
  - step-13-responsive-accessibility
  - step-14-complete
inputDocuments:
  - planning-artifacts/prd.md
  - planning-artifacts/prfaq-bmad01.md
  - planning-artifacts/prfaq-bmad01-distillate.md
---

# UX Design Specification bmad01

**Author:** Team1
**Date:** 2026-05-14

---

## Executive Summary

### Project Vision

PWT (Project Working Time) is an internal Android application replacing Excel-based project time tracking for <100 users at Shanghai Qizhi Intelligence. The app enforces daily time entry through push notifications, provides a structured four-role approval workflow, and maintains an authoritative cloud dataset — eliminating spreadsheet chasing and data integrity issues.

### Target Users

- **Team Member** — Enters time against assigned projects, responds to push reminders, resubmits rejected entries. Wants to log hours quickly and stop being chased.
- **Project Manager** — Reviews and approves/rejects entries with comments, sees rollups across multiple projects. Wants to close the week in minutes, not hours.
- **PMO Manager** — Creates projects, assigns PMs to projects, monitors budgets, exports filtered reports. Wants visibility without manual consolidation.
- **System Administrator** — Manages user accounts, roles, and the holiday calendar. Wants the system to run itself day-to-day.

### Key Design Challenges

- Driving daily entry habit through non-intrusive, holiday-aware push notifications
- Serving four distinct role-based views from a single Android app with clear navigation
- Delivering a measurably faster experience than the Excel process it replaces

### Design Opportunities

- Sub-10-second notification-to-submission flow for team members
- Insightful PM dashboard that turns data review into a quick, satisfying session
- One-tap approval workflow that makes the weekly close feel effortless

## Core User Experience

### Defining Experience

PWT serves two primary interaction loops — time entry for Team Members and approval management for Project Managers — each optimized for speed and clarity within their role context.

**Team Member Loop:** Login → Role-based home → Select assigned project → Enter hours + note → Submit → Repeat for additional projects

**PM Loop:** Login → Approval request list → Review entry → Approve or Reject (with comment if rejected) → Next request
Also: Summary views toggled by daily/weekly/monthly/project-period, filtered by PM's managed projects.

### Platform Strategy

- **Platform:** Android-native (Kotlin/Java)
- **Network:** Online-only — all operations require cloud server connectivity
- **Authentication:** Login screen with credentials, session persistence
- **Notifications:** Firebase Cloud Messaging for daily push reminders
- **Distribution:** APK sideloading, no Play Store dependency
- **Input:** Touch-optimized with large tap targets and minimal text entry

### Effortless Interactions

- **Notification-to-entry:** Tapping a push reminder opens directly to the time entry form, pre-contextualized for the current day
- **Project selection:** Team Members see only their assigned projects — no searching, no scrolling through irrelevant options
- **PM approval flow:** Open, review, approve/reject — one entry at a time in a focused session
- **Summary toggles:** PM can switch between daily/weekly/monthly/project-period views without losing context
- **Project filtering:** PM can select from projects they manage to scope the summary

### Critical Success Moments

- **First entry:** Team Member completes a time entry in under 30 seconds — immediately better than Excel
- **Friday close:** PM opens the app, reviews the week's entries, and approves everything in a single focused session
- **Rejection with comment:** PM rejects with a reason, and the Team Member sees it immediately — no chasing or follow-up needed
- **Summary clarity:** PMO/PM sees meaningful rollup data that surfaces budget risks without manual calculation

### Experience Principles

1. **Speed first** — Every interaction should save taps, not add them. The entry loop and approval loop must feel frictionless.
2. **Role-adapted** — The UI presents exactly what each role needs, nothing more. No settings, no irrelevant data.
3. **Clear status** — Every entry has an unambiguous state (pending, approved, rejected with reason). No grey areas.
4. **Honest audit trail** — Submission timestamps are never hidden. Back-entry is allowed but always transparent.

## Desired Emotional Response

### Primary Emotional Goals

- **Relieved** — The core feeling. Team Members are relieved they don't have to remember or get chased. PMs are relieved the week closes in minutes. PMO is relieved the data is clean and consolidated.
- **Confident** — Users trust that the data is accurate and complete. PMs approve entries knowing the audit trail is honest. PMO exports reports without second-guessing the numbers.

### Emotional Journey Mapping

- **Notification received (Team Member):** Slight acknowledgment — "right, let me knock this out" — not annoyance, not guilt
- **Entry submitted:** Quick satisfaction — "done, took 10 seconds, moving on"
- **Friday approval session (PM):** Relief of a closed week — "all done, data is clean, no chasing needed"
- **Report export (PMO):** Quiet confidence — "these numbers are right, no manual fixes required"
- **Returning to the app:** Familiar and routine — the app is a tool, not a task in itself

### Micro-Emotions

| Desired | To Avoid |
|---------|----------|
| Relief | Guilt (for forgetting to log) |
| Confidence | Frustration (slow flows, unclear status) |
| Routine ease | Embarrassment (being called out for missing entries) |
| Trust | Skepticism ("is this data right?") |

### Design Implications

- **Relief** → Notification-to-entry flow must be under 10 seconds. No friction, no extra steps.
- **Confidence** → Clear status indicators on every entry (pending/approved/rejected). PM summary numbers should feel authoritative.
- **Avoid frustration** → Every action gives clear feedback. Submit confirms instantly. Approval is a single tap.
- **Avoid embarrassment** → Rejection comments are private between PM and Team Member. Reminders are gentle, not accusatory.

### Emotional Design Principles

1. **Make the right thing easy** — The path of least resistance is always the correct action.
2. **Trust through transparency** — Show the data, show the status, show the audit trail. No ambiguity.
3. **Quiet competence** — The app should feel like a reliable teammate, not a taskmaster.
4. **Private corrections** — Rejections and comments are one-to-one, never public.

## UX Pattern Analysis & Inspiration

### Inspiring Products Analysis

**TAPD (WeChat Work):** Familiar enterprise project management tool with role-based views and notification-driven task workflows. Key lesson: role-adapted views that show exactly what each user needs.

**Dingtalk:** Enterprise communication and attendance platform with daily check-in habit loops and OA approval workflows. Key lesson: notification → single-action completion flow minimizes friction for routine tasks.

### Transferable UX Patterns

- **Notification-to-action:** Both TAPD and Dingtalk drive engagement through actionable notifications. PWT should follow the same pattern — the push reminder is the primary entry point, not the app icon.
- **Role-based home screens:** TAPD's role differentiation proves users navigate faster when they see only their relevant features. PWT should present completely different home screens for each role.
- **Single-tap approval:** Dingtalk's approval cards (approve/reject/comment) are the proven pattern for Jiawei's workflow.
- **Calendar-aware scheduling:** Dingtalk's holiday calendar handling demonstrates the complexity of China's holiday system — PWT's admin calendar should follow similar patterns.

### Anti-Patterns to Avoid

- **Feature bloat:** Both TAPD and Dingtalk try to do everything. PWT must resist adding "just one more feature" — it's a time tracking tool, nothing more.
- **Over-navigation:** TAPD sometimes requires too many drill-downs. PWT's entry and approval flows should minimize screen transitions.
- **Notification fatigue:** Dingtalk's aggressive notification strategy can annoy users. PWT's weekend/holiday awareness is the right approach — fewer, better-timed notifications.

### Design Inspiration Strategy

- **Adopt:** Notification-card UX pattern, role-based home screens, single-tap approval
- **Adapt:** Dingtalk's attendance check-in → simplified to project selection + hours entry
- **Avoid:** Feature creep, deep navigation menus, notification overload

## Design System Foundation

### Design System Choice

**Material Design 3 (Material You)** — Google's latest design system for Android, providing proven components, accessibility defaults, and dynamic theming out of the box.

### Rationale for Selection

- **Android-native alignment** — Material 3 is the standard design language for modern Android apps built with Jetpack Compose
- **Speed of delivery** — Pre-built components (cards, buttons, dialogs, navigation bars) mean the single engineer doesn't need to design from scratch
- **Accessibility built-in** — Proper contrast ratios, touch target sizes, and screen reader support come free with the system
- **Dynamic theming** — Color schemes and typography can be customized to give PWT its own identity without designing every component
- **Internal tool pragmatism** — Uniqueness isn't a priority for <100 users; consistency and usability are

### Implementation Approach

- **UI Framework:** Jetpack Compose with Material 3 Compose libraries
- **Theme:** Define a custom color scheme (brand palette) and typography scale that reflects Shanghai Qizhi Intelligence's internal branding
- **Components:** Leverage Material 3 components — TopAppBar, NavigationBar, Card, Button, TextField, DatePicker, Dialog, Snackbar
- **Dark mode:** Support system dark theme via Material 3's dynamic dark color scheme

### Customization Strategy

- **Color palette:** Define a primary and secondary color that differentiates PWT from "stock Android" while keeping Material's proven contrast rules
- **Typography:** Use the system font (Noto Sans SC for Chinese text support) with Material's type scale
- **Component variants:** Where the PRD demands a unique interaction (e.g., the approval card), customize Material's Card component rather than building from scratch
- **Iconography:** Use Material Icons throughout for consistency

## 2. Core User Experience

### 2.1 Defining Experience

**Notification-to-submission loop** — PWT's defining interaction is the time entry flow for Team Members. Tapping a push reminder opens a pre-contextualized entry form, and the user completes their log in seconds with minimal input.

### 2.2 User Mental Model

Users currently fill Excel spreadsheets at the end of the week — a batch process they dread. PWT shifts this to a daily habit model, inspired by Dingtalk's attendance check-in: notification arrives → quick action → done. Users don't "manage time" — they respond to a nudge and move on.

### 2.3 Success Criteria

- **Speed:** Entry completed in under 10 seconds from notification tap
- **Completion rate:** 80%+ daily compliance within first month
- **User sentiment:** Team Members describe it as "quick" and "no big deal" — not a chore
- **PM relief:** PMs no longer chase for missing entries

### 2.4 Novel UX Patterns

Mostly established patterns (notification-to-action, form entry, list selection). The unique twist is the **preset hour buttons** on the numeric keypad — reducing a text-input action to a single tap for common durations (1h, 2h, 4h, 8h).

### 2.5 Experience Mechanics

**1. Initiation:**
- Push notification arrives on weekdays (holiday-aware)
- User taps notification → app opens directly to time entry form
- Date is pre-selected to today
- Projects shown: only those assigned to the user

**2. Interaction:**
- User taps a project to select it
- Numeric keypad with preset hour buttons (1h, 2h, 4h, 8h) + custom input
- Optional note field for description
- Tap Submit

**3. Feedback:**
- Submission confirmation with animation/toast ("Logged! ✅")
- Entry appears in today's log with "Pending" status
- If working on multiple projects: lands back on project list for next entry

**4. Completion:**
- User can close the app or continue with another entry
- End-of-day: all entries submitted, no further reminders for today
- PM sees entries appear in their approval queue in real time

## Visual Design Foundation

### Color System

**Primary Palette:**
- **Primary:** #1565C0 (steady blue)
- **On Primary:** #FFFFFF
- **Primary Container:** #D1E4FF
- **On Primary Container:** #001D36

**Secondary Palette:**
- **Secondary:** #546E7A (slate/muted teal for accents)
- **On Secondary:** #FFFFFF

**Surface & Background:**
- **Background (light):** #F8F9FA (cool light gray)
- **Surface:** #FFFFFF (cards, sheets)
- **On Surface:** #1A1C1E
- **Surface Variant:** #E7EBEE

**Status Colors:**
- **Approved:** #2E7D32 (green)
- **Pending:** #F9A825 (amber)
- **Rejected:** #D32F2F (red)

**Dark Mode:**
- **Background:** #1A1C1E
- **Surface:** #2D3033
- **Primary (dark):** #9ECAFF

### Typography System

- **Primary font:** Noto Sans SC (system font on Android, excellent Chinese + Latin support)
- **Headings:** Medium weight, 20sp (H2), 16sp (H3)
- **Body:** Regular weight, 14sp
- **Labels/Buttons:** Medium weight, 14sp, all-caps
- **Caption:** Regular weight, 12sp
- **Numeric entry:** Semi-bold at 24sp for emphasis

### Spacing & Layout Foundation

- **Base unit:** 8px grid (Material 3 standard)
- **Card padding:** 16px
- **Touch targets:** Minimum 48dp (Material accessibility standard)
- **Layout:** Single-column scroll with clear visual hierarchy
- **Gutters:** 16px standard margins

### Accessibility Considerations

- **Contrast:** All text/background pairs meet WCAG AA (4.5:1 for body text)
- **Touch targets:** All interactive elements ≥48dp
- **Error states:** Color + icon indicators (not color-only)
- **Dark mode:** Full support via Material 3 dynamic theming

## Design Direction Decision

### Design Directions Explored

Three visual directions were generated as an interactive HTML showcase:

- **Direction A: Card-First** — Spacious card-based layout with airy whitespace, generous touch targets, and clear visual separation between actions. Prioritizes the "relieved" emotional goal.
- **Direction B: List-Dense** — Compact list-based layout optimized for data scanning and power users. Prioritizes the "confident" emotional goal.
- **Direction C: Bottom Nav** — Tab-based navigation balancing scan-ability and tap-ability with a persistent bottom bar.

### Chosen Direction

**Direction A: Card-First** — Selected for its alignment with PWT's core experience values: simplicity, speed, and clarity. The card-based layout reduces cognitive load for Team Members making quick daily entries, while providing clear visual hierarchy for PMs reviewing approvals.

### Design Rationale

- Card separation maps naturally to the discrete action of "log one project entry"
- Generous whitespace and touch targets support the sub-10-second entry goal
- Clear visual boundaries reduce errors (less tapping the wrong item on mobile)
- The airy feel reinforces the "relieved" emotional response — the app feels easy, not dense
- Material 3 cards are well-supported in Jetpack Compose, making implementation straightforward

### Implementation Approach

- Use Material 3 Card components as the primary container for projects and entries
- Left-border accent colors on cards for status indication (blue=active, amber=pending, green=approved, red=rejected)
- Consistent 16px card padding and 12px card spacing
- CTA buttons inside cards (Primary for active project, Outlined for others)
- Status chips inside cards for quick scanning

## User Journey Flows

### Journey 1: Team Member Time Entry

**Entry Point:** Push notification (primary) or app icon (secondary)

```mermaid
flowchart TD
    A[Push Notification: "Log today's hours"] --> B[Tap Notification]
    B --> C{App opens}
    C --> D[Pre-selected: Today's date<br/>Shows assigned projects as cards]
    D --> E[User taps project card]
    E --> F[Time Entry Screen]
    F --> G[Preset hour buttons: 1h/2h/4h/8h]
    G --> H[Optional: Add note]
    H --> I[Tap Submit]
    I --> J{Success?}
    J -->|Yes| K[Toast: "Logged! ✅"]
    K --> L{More projects?}
    L -->|Yes| D
    L -->|No| M[Back to Home<br/>Entry appears as Pending]
    J -->|Error| N[Error toast<br/>Retry option]
    N --> H
```

**Flow Details:**

| Step | User Action | System Response | Feedback |
|------|-----------|----------------|----------|
| 1 | Tap notification | Opens app to time entry form, date pre-set to today | Smooth transition, no loading |
| 2 | Tap project card | Opens entry screen with project name, keypad | Card highlight animation |
| 3 | Tap hour preset (1h/2h/4h/8h) | Fills hours field | Button highlight, number updates |
| 4 | (Optional) Type note | Text input | Character count |
| 5 | Tap Submit | Validates and sends to server | Spinner → ✅ toast |
| 6 | Auto-redirect to project list | Shows remaining projects for additional entry | Smooth transition |

### Journey 2: PM Approval Flow

**Entry Point:** App icon → PM home screen shows pending approvals

```mermaid
flowchart TD
    A[PM opens app] --> B[Role-based home screen]
    B --> C[Shows pending approvals count<br/>Grouped by team member]
    C --> D[Tap approval card]
    D --> E[Entry detail view]
    E --> F{Decision}
    F -->|Approve| G[Confirm: one tap]
    G --> H[Entry moves to Approved<br/>Timestamp recorded]
    F -->|Reject| I[Prompt for comment]
    I --> J[Type/select rejection reason]
    J --> K[Submit rejection]
    K --> L[Team Member notified<br/>Entry status: Rejected]
    H --> M{More pending?}
    L --> M
    M -->|Yes| D
    M -->|No| N[Done. Summary updated.]
```

**Edge Cases:**

- **Rejected entry resubmission:** PM sees original + corrected version side-by-side
- **Bulk approval:** Long-press to select multiple entries, approve all at once
- **PMO override:** PMO Manager can edit/override approved entries with audit note

### Journey 3: PMO Project Summary & Export

```mermaid
flowchart TD
    A[PMO opens app] --> B[Org-wide dashboard]
    B --> C[All projects listed<br/>Budget vs actual bars]
    C --> D[Tap project card]
    D --> E[Project detail: hours, team, budget]
    E --> F[Filter by period: D/W/M/Q]
    F --> G[Tap Export]
    G --> H[Choose format: CSV / Excel]
    H --> I[Select date range]
    I --> J[Generate and download]
    J --> K{Success?}
    K -->|Yes| L[File saved. Share option.]
    K -->|Error| M[Retry or export partial data]
```

### Journey 4: PMO Project Creation & PM Assignment

**Entry Point:** PMO dashboard → "Manage Projects" section

```mermaid
flowchart TD
    A[PMO opens app] --> B[PMO Dashboard]
    B --> C[Tap "Manage Projects"]
    C --> D[Project list view<br/>+ Create New button]
    D --> E{Action}
    E -->|Create Project| F[Project Creation Form]
    E -->|Manage Existing| G[Tap existing project]
    
    F --> H[Enter Project Name]
    H --> I[Enter Project ID / Code]
    I --> J[Optional: Description]
    J --> K[Tap Create]
    K --> L{Success?}
    L -->|Yes| M[Project created.<br/>Now assign PM?]
    L -->|Error| N[Show validation error]
    N --> H
    
    M --> O{Assign PM now?}
    O -->|Yes| P[Select PM from user list]
    O -->|Skip| Q[Back to project list]
    
    P --> R[PM assigned.<br/>Permissions applied.]
    R --> Q
    
    G --> S[Project Detail View]
    S --> T{Actions}
    T -->|Change PM| U[Select new PM]
    T -->|Edit Project| V[Edit name/ID/description]
    T -->|Deactivate| W[Confirm deactivation]
    U --> X[PM reassigned<br/>Permissions transfer]
    V --> Y[Project info updated]
    W --> Z[Project deactivated<br/>Data preserved]
```

**Key Features of the Project Management Interface:**

| Element | Design |
|---------|--------|
| **Project List** | Card list showing project name, ID, current PM, member count, status (active/inactive) |
| **Create Form** | Name field, Project ID field (auto-validate uniqueness), optional description |
| **PM Selector** | Searchable dropdown/user list filtered by PM role. Shows current PM's name |
| **Edit Mode** | Inline editing on project detail screen — tap to edit field |
| **Deactivation** | Soft-delete — project data preserved but hidden from team member entry lists |

**Edge Cases:**
- **Duplicate Project ID:** Real-time validation before form submission
- **Reassigning PM:** Old PM loses access to that project's data; new PM gains immediate visibility
- **PM without PM role:** Filter selector to only show users with PM role (set by System Admin)
- **Deactivating a project:** Existing time entries preserved. Team Members can no longer log time against it. PMO can reactivate later.

### Journey 5: PM Team Member Management

**Entry Point:** PM opens a project they manage → views project details

```mermaid
flowchart TD
    A[PM opens app] --> B[PM Dashboard]
    B --> C[Project list<br/>(projects PM manages)]
    C --> D[Tap project card]
    D --> E[Project Detail View]
    E --> F[Tap "Manage Team"]
    F --> G[Current team member list]
    G --> H{Action}
    
    H -->|Add Member| I[Search user directory]
    H -->|Remove Member| J[Select member to remove]
    H -->|Change Role| K[Select member → change role]
    
    I --> L[Type name to search]
    L --> M[Select user from results]
    M --> N[Confirm: Add to project]
    N --> O[User added.<br/>Can now log time against project]
    
    J --> P[Select member]
    P --> Q[Confirm removal]
    Q --> R[Member removed.<br/>Existing entries preserved.]
    
    K --> S[Select new role]
    S --> T[Confirm role change]
    T --> U[Role updated.<br/>Permissions adjusted.]
```

**Key Features of the Team Management Interface:**

| Element | Design |
|---------|--------|
| **Team List** | Card list of current team members showing name, role, status (active/inactive in project) |
| **Add Member** | Searchable directory of all system users. Filterable by name/role. Select → confirm |
| **Remove Member** | Warning dialog before removal. Existing entries stay, but user can no longer log new time |
| **Role within Project** | Simple role assignment if project needs differentiated access (view-only, can log, etc.) |

**Edge Cases:**
- **Adding already-assigned member:** System warns "User is already a member of this project" and prevents duplicate
- **Removing last PM:** Cannot remove the only PM from a project without assigning a replacement first
- **Removing member with pending entries:** Pending entries remain; PM can still approve/reject them
- **Deactivated users:** Show as "Inactive" in team list. Cannot be added to projects

### Journey Patterns

- **Card-as-button:** Every actionable item is a tappable card with left-border status color
- **Notification → action:** Deep link from notification to the exact screen needed
- **Inline approval:** Act on content without navigating to a separate screen
- **Status color coding:** Blue (active), Amber (pending), Green (approved), Red (rejected)

### Flow Optimization Principles

1. **Minimum taps to value** — The time entry flow must not exceed 3 taps (project → hours → submit) for the common case
2. **Progress transparency** — Users always know where they are and what's next
3. **Forgiving entry** — Back-entry, resubmission, and PMO override cover all correction scenarios
4. **Batch operations** — PMs and PMO should be able to act on multiple items without repeating the same flow

## Component Strategy

### Design System Components (Material 3)

**Available and reused as-is:**
- **TopAppBar** — Screen title and role indicator
- **NavigationBar** — Bottom tab navigation for multi-view roles (PM, PMO)
- **Button (Filled / Outlined / Text)** — Primary actions, secondary actions, inline links
- **TextField** — Notes, rejection comments, project name/ID fields
- **DatePicker** — Date selection for back-entry and report filtering
- **Dialog** — Confirmation for deactivation, removal, and rejection
- **Snackbar** — Success/error toasts after submission and approval
- **Chips** — Status indicators (Pending, Approved, Rejected) and filter toggles
- **ProgressIndicator** — Loading states during submission and export
- **BottomSheet** — Extended actions (e.g., export format selection)

### Custom Components

#### Approval Card
**Purpose:** Display a time entry in the PM's review queue with inline actions
**Anatomy:** Left-border color status bar | Team member name + status chip | Project name, hours, date | Note/description | Approve + Reject buttons
**States:**
| State | Left Border | Status Chip | Actions |
|-------|-------------|-------------|---------|
| Pending | Amber (#F9A825) | "Pending" amber | Approve + Reject visible |
| Approved | Green (#2E7D32) | "Approved" green | None (read-only) |
| Rejected | Red (#D32F2F) | "Rejected" red | Edit + Resubmit (team member view) |
**Variants:** Compact (summary list, no note) / Expanded (full detail with note + inline actions)

#### Preset Hour Keypad
**Purpose:** Enable sub-10-second time entry with minimal typing
**Anatomy:** Display area (selected hours) | Preset row (1h, 2h, 4h, 8h) | Numeric keypad (0-9, backspace) | Decimal support (0.5h)
**States:** Default (empty) / Active (value entered) / Submitted (disabled during API call)
**Behavior:**
- Tap preset → fills value instantly, highlights selected preset
- Tap keypad number → custom value (overrides preset if modified)
- Backspace → clear last digit

#### Status Timeline Chip
**Purpose:** Show the audit trail of an entry's lifecycle (submitted → approved/rejected)
**Anatomy:** Horizontal stepper with icon + timestamp per status change
**States:** Submitted (clock icon, gray) / Pending (hourglass, amber) / Approved (checkmark, green) / Rejected (x, red with comment preview)
**Content:** "Submitted May 14, 5:30pm → Approved May 14, 5:45pm by Jiawei"

#### Project Member Selector
**Purpose:** Searchable user directory for PMs to add members to projects
**Anatomy:** Search bar | Filterable user list (name, role, department) | Add/Remove button per user | Selected count
**States:** Empty (no results) / Results / Selected (user highlighted with checkmark) / Error (user already assigned)
**Behavior:**
- Type to search (filters by name in real time)
- Tap user → toggle selection
- Confirm → adds all selected to project

### Component Implementation Strategy

- **Build using Material 3 tokens** — All custom components use the same color, typography, and spacing tokens from the Material 3 theme, ensuring visual consistency
- **Jetpack Compose custom composables** — Each custom component is a reusable `@Composable` function with typed parameters
- **State-driven** — Components accept state enums and render the correct visual variant automatically
- **Accessibility:** All components support content descriptions, keyboard navigation, and minimum touch targets (48dp)

### Implementation Roadmap

**Phase 1 — Core (MVP):**
1. **Approval Card** — Critical for PM review flow. Needed for Day 1.
2. **Preset Hour Keypad** — Critical for Team Member entry flow. Needed for Day 1.

**Phase 2 — Supporting (MVP+):**
3. **Project Member Selector** — Needed for PM team management. Required before multi-user rollout.
4. **Status Timeline Chip** — Enhances transparency but not blocking. Can ship shortly after MVP.

**Phase 3 — Enhancement:**
5. **Export Preview Sheet** — Bottom sheet with format/range selection for PMO reporting

## UX Consistency Patterns

### Button Hierarchy

| Level | Style | Usage |
|-------|-------|-------|
| **Primary** | Filled, #1565C0 background | The main action on a screen (Submit, Approve, Save, Create) |
| **Secondary** | Outlined, #1565C0 border/text | Alternative actions (Log Time for non-focus projects, Cancel) |
| **Destructive** | Outlined, #D32F2F border/text | Irreversible actions (Deactivate project, Remove member) |
| **Inline** | Text only, #1565C0 | Links, "View details", "See all" |

**Rules:**
- Maximum one Primary button per screen
- Primary at bottom of form screens (thumb zone on mobile)
- Destructive actions always require confirmation dialog

### Feedback Patterns

| Type | Component | When | Duration |
|------|-----------|------|----------|
| **Success** | Snackbar with ✅ icon | Entry submitted, entry approved, project created | 3s auto-dismiss |
| **Error** | Snackbar with ❌ icon | Network failure, validation error, server error | 5s auto-dismiss + retry action button |
| **Warning** | Inline chip/text | Duplicate project ID, user already assigned, budget near limit | Persistent until resolved |
| **Confirmation** | Dialog (AlertDialog) | Deactivate project, remove member, reject entry | User must act |
| **Info** | Snackbar or Chip | "No entries today", "Team fully submitted" | 3s auto-dismiss |

**Error Recovery:**
- Failed submission → Retry button in snackbar
- Validation error → Inline error message below the specific field
- Network error → Snackbar: "Connection lost. Your data is safe."
- Timeout → Snackbar: "Taking longer than usual. Retry?"

### Form Patterns

| Form | Fields | Validation |
|------|--------|------------|
| **Time Entry** | Project (select card) → Hours (preset/keypad) → Note (optional) | Hours > 0 |
| **Project Create** | Name (required), ID (required, unique), Description (optional) | ID uniqueness checked on input |
| **Rejection** | Comment (required) | Non-empty |
| **Add Member** | Search field (filters results) | User not already assigned |

**Form Design Rules:**
- Single-column layout only (mobile-first)
- Submit button always visible (fixed at bottom or at field end)
- Validation on field exit (not on every keystroke)
- Form state preserved on rotation/navigation back

### Navigation Patterns

| Role | Navigation | Screens |
|------|-----------|---------|
| **Team Member** | Stack (back navigation) | Home → Entry → Success |
| **PM** | Bottom Nav + Stack | Dashboard \| Summary \| Projects → detail screens |
| **PMO** | Bottom Nav + Stack | Overview \| Projects \| Admin → detail screens |
| **System Admin** | Bottom Nav + Stack | Users \| Calendar \| Settings |

**Rules:**
- Back button always returns to previous screen (Android back stack)
- Bottom Nav shows only tabs relevant to the role
- Deep links (notification) bypass Bottom Nav and open target screen directly

### Empty & Loading States

| State | Design | Content |
|-------|--------|---------|
| **No entries yet** | Illustration + message | "No entries logged today. Tap the button below to get started." |
| **No pending approvals** | Checkmark illustration | "All caught up! No pending approvals." |
| **No projects assigned** | Empty card list | "You haven't been assigned to any projects yet." |
| **Loading** | Circular progress indicator | Centered, replaces content area |
| **Pull to refresh** | Standard Material pull-to-refresh | Available on all list/dashboard screens

### System Administrator Interface (Rella)

Rella has three primary work areas accessible via bottom navigation tabs: **Users**, **Calendar**, and **Settings**.

**Tab 1 — User Management:**

```mermaid
flowchart TD
    A[Rella opens app] --> B[Admin Dashboard]
    B --> C[Tab: Users]
    C --> D[User list: name, role, status<br/>+ Add User button]
    D --> E{Action}
    E -->|Add User| F[User creation form]
    E -->|Edit User| G[Tap user → detail view]
    E -->|Deactivate| H[Swipe/select → confirm]
    
    F --> I[Name, Email, Role, Department]
    I --> J[System generates temp password]
    J --> K[User created. Activated.]
    
    G --> L[Edit name, role, department]
    L --> M[Role change? Confirm permissions]
    M --> N[Updated.]
    
    H --> O[Confirm dialog]
    O -->|Deactivate| P[User deactivated<br/>Cannot log in or access data]
    O -->|Cancel| Q[No change]
    
    P --> R[User status: Inactive<br/>Data preserved]
```

| Element | Design |
|---------|--------|
| **User List** | Filterable list with name, role, status (Active/Inactive) chips, search bar at top |
| **Create Form** | Name, email, role dropdown (Team Member / PM / PMO / Admin), department, auto-generated credentials |
| **Role Change** | Warning dialog: "Changing role will update permissions immediately. Confirm?" |
| **Deactivation** | Soft-delete with reason optional. Data preserved. User cannot log in. |

**Tab 2 — Holiday Calendar:**

```mermaid
flowchart TD
    A[Tab: Calendar] --> B[Calendar view<br/>Month grid with holiday markers]
    B --> C{Action}
    C -->|Add Holiday| D[Date picker → select date]
    C -->|Edit Holiday| E[Tap existing holiday]
    C -->|Remove Holiday| F[Tap → confirm remove]
    
    D --> G[Select date]
    G --> H[Name: e.g. "National Day"]
    H --> I[Type: Public / Company]
    I --> J[Holiday added.<br/>Reminders skip this date]
    
    E --> K[Edit name or type]
    K --> L[Updated.]
    
    F --> M[Confirm removal]
    M --> N[Holiday removed.<br/>Reminders resume for this date]
```

| Element | Design |
|---------|--------|
| **Calendar Grid** | Standard Material 3 DatePicker monthly view. Holidays marked with colored dots (blue=public, green=company) |
| **Add Holiday** | Tap a date → bottom sheet opens → enter name + select type → save |
| **Holiday Types** | Public holiday (national, system preset suggestions) / Company holiday (organization-specific) |
| **Bulk Import** | Option to import annual holiday list (future enhancement) |

**Tab 3 — System Oversight:**

| Element | Design |
|---------|--------|
| **Dashboard** | Summary cards: Total users, Active projects, Entries today, Pending approvals |
| **All Projects** | Read-only list of all projects with budgets, burn rates, status |
| **All Entries** | Read-only access to any time entry across the org. Filterable by user, project, date |
| **Data Export** | Full system data export (all projects, all users, date range filter) |

**Edge Cases:**
- **Deactivating a PM or PMO:** Active projects must be reassigned before deactivation completes
- **Admin self-deactivation:** Prevented — at least one System Admin must always exist
- **Holiday conflicts:** If two holidays on the same date, warn but allow (displays both)
- **Calendar year rollover:** Admin pre-loads next year's holidays. Old year is read-only

## Responsive Design & Accessibility

### Responsive Strategy

PWT is an **Android phone-only** application (online-only, APK sideloaded). No tablet or desktop variants in scope.

| Aspect | Approach |
|--------|----------|
| **Target devices** | Android phones, 5.0"–6.9" screens, portrait primary |
| **Layout** | Single-column scroll, full-width cards, bottom navigation |
| **Landscape** | Accept landscape but optimize for portrait (primary use case: one-handed entry) |
| **Orientation lock** | Allow rotation but all critical flows work in portrait |
| **Font scaling** | Follow system font size (Android accessibility setting) |

### Accessibility Strategy

**Target: WCAG 2.1 AA compliance**

| Requirement | Implementation |
|-------------|---------------|
| **Color contrast** | All text/background pairs ≥ 4.5:1 ratio (enforced by Material 3 tokens) |
| **Touch targets** | All interactive elements ≥ 48dp (Material 3 default) |
| **Screen reader** | Content descriptions on all icons, images, and action buttons (Android TalkBack) |
| **Focus indicators** | Visible keyboard navigation focus rings (for external keyboard users) |
| **Error identification** | Color + icon + text description (not color-only) |
| **Status messages** | Snackbar announcements read by TalkBack |
| **Font scaling** | All layouts tested at 200% system font size |
| **Reduced motion** | Respect Android "Remove animations" setting |

### Testing Strategy

**Responsive:**
- Test on 3 screen sizes: small (5.0"), medium (6.1"), large (6.9")
- Test in portrait and landscape
- Test with system font scaling at 100%, 150%, 200%

**Accessibility:**
- TalkBack navigation test (complete all core journeys with eyes closed)
- Color blindness simulation (protanopia/deuteranopia — status indicators use icon + color)
- Contrast ratio verification for all text/background combinations
- Touch target audit (48dp minimum, no overlapping targets)

### Implementation Guidelines

- Use Material 3 Compose components (built-in accessibility support)
- Provide `contentDescription` on all `Icon` and `Image` composables
- Use `Modifier.semantics {}` for custom components
- Test with `LayoutInspector` for touch target verification
- Use `animateColorAsState` with `animationSpec = tween()` for reduced motion compliance |
