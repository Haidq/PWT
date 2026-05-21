---
title: "PRFAQ: bmad01"
status: "complete"
created: "2026-05-13T05:58:25.540Z"
updated: "2026-05-13T06:00:00.000Z"
stage: "5"
inputs: []
concept_type: "internal-tool"
---

# PWT Launches — Ditch the Excel Timesheets, Track Project Hours from Your Phone

## New internal Android app gives Shanghai Qizhi Intelligence project teams a real-time way to log, approve, and manage time — no more chasing spreadsheets or guessing whether the data is right.

**Shanghai** — If your project team still tracks time in Excel files that get emailed around, you know the pain. Versions multiply. Numbers drift. By the time the project manager has all the data, it's already stale. Today, Shanghai Qizhi Intelligence is launching **PWT (Project Working Time)**, an Android application built for how project teams actually work — real-time time entry, structured approval, and centralized administration, all from a phone. Four roles keep everything running: team members, project managers, PMO managers, and system administrators.

**The old way:** Each team member fills a spreadsheet. If they remember. Emails it to the PM — if they get around to it. The PM manually reviews, chases missing entries, and consolidates, chasing people who forgot or delayed. The PMO manager has no easy way to see who's working on what, enforce naming conventions, or pull a clean summary. One typo in a cell can throw off a whole report. By Friday, the data is already incomplete.

**PWT changes that.** Team members get a gentle nudge on their phone — just a reminder to log their hours, skipping weekends and holidays automatically. Open the app, pick the project, enter the time. Done. No remembering, no chasing. Project managers see entries appear in real time and approve with one tap. PMO managers manage users, roles, projects, and export reports — all from a single dashboard. No files. No chasing. No guessing whether the data is right.

> "We've been running on Excel timesheets for years, and the friction just keeps mounting — lost files, delayed approvals, data you can't trust. PWT gives us a dedicated workflow that removes all that overhead. It's the difference between herding spreadsheets and actually running projects."
> — Sponsor, Shanghai Qizhi Intelligence

### How It Works

**For team members:** Install the app, log in, and you see your assigned projects. When it's time to log, PWT sends you a reminder on your phone — no need to remember. Tap the notification, enter your hours, add a note, submit. Done for the day. Weekends and holidays are skipped automatically.

**For project managers:** Open the dashboard. See pending entries grouped by team member. Review, approve, or send back with a comment. Everything recorded, nothing lost.

**For PMO managers:** Full control — create projects with codes, assign specific projects to team members, manage user roles and permissions, and export time data whenever you need it. The system ensures data consistency from entry to export.

**For system administrators:** Complete access to the entire system — manage all users and roles across the organization, configure system settings, and oversee every aspect of PWT. No restrictions.

> "I used to spend Friday afternoons chasing spreadsheets. Now I open the app, tap through approvals in 10 minutes, and close the week. It's that simple."
> — Project Manager, Shanghai Qizhi Intelligence

### Getting Started

PWT is rolling out to all project teams starting this quarter. Your PMO manager will send an invite to register. Just install the app on your Android device, log in with your company credentials, and you're ready.

<!-- coaching-notes-stage-2
- App name finalized: PWT (Project Working Time)
- Company: Shanghai Qizhi Intelligence
- Concept type: Internal enterprise tool, not a commercial product
- Friction point established: Excel-based tracking with sharing delays, data integrity issues, AND forgotten entries
- Added feature: Smart push reminders skipping weekends and holidays
- Headline framing: Focused on replacing an existing pain (Excel) rather than introducing a new concept
- Key differentiator: Real-time visibility + structured 4-role approval workflow + automated reminders vs. flat spreadsheet
- Roles defined: Team Member, Project Manager, PMO Manager, System Administrator (full access, oversees all)
- PMO responsibility refined: Can assign specific projects to team members
- Not explored: Specific UX details, technical stack, rollout timeline — kept for later stages
- Quotes are archetypal (Sponsor, PM) — should be replaced with real names when available
-->

---

## Customer FAQ

### Q: What happens if I miss the reminder and forget to log my time? Can I go back and enter it later?
A: Yes, you can go back and enter time for any past date — no hard cutoff. However, the system records the actual date and time of entry, so it's always clear whether the time was logged on the day or filled in later. Flexibility with an honest audit trail.

### Q: A PM rejected my entry — now what? Does the app tell me why, and can I edit and resubmit easily?
A: The PM leaves a comment explaining why the entry was rejected — you'll see the reason right in the app. Simply edit the entry based on the feedback and resubmit for approval. The PM sees the updated version immediately. No emails, no spreadsheet back-and-forth.

### Q: Our holiday schedule isn't just national holidays — we have company-specific days off. Who sets the holiday calendar?
A: The system administrator manages the holiday calendar directly in PWT. They can add national holidays, company-specific days off, and any other non-working days. The reminder engine automatically checks this calendar — no nudges on off days, no gaps in the log.

### Q: How long does it take to actually roll this out?
A: PWT will be deployed starting next month. Once the system administrator sets up accounts, projects, and assignments, everyone can install and start logging the same day. No complex configuration.

### Q: Can I edit time entries from last week or last month? Is there a cutoff after PM approval?
A: Once the PM approves an entry, the team member can no longer modify it. If a correction is needed, the team member contacts the PMO manager, who can make the correction directly. This preserves approval integrity while allowing fixes for genuine errors.

### Q: What reports can the PMO actually export?
A: The PMO manager can export time data filtered by project, by person, by day, or by month — in any combination. Whether finance needs total hours per project for the quarter or a daily breakdown per team member, you can generate and export reports in common formats.

### Q: I use my personal phone. Is my data stored on the device? What if I lose my phone?
A: Each role stores only the data they need: team members see only their own entries, PMs see their managed projects, PMO managers and system administrators see full data. All data is synced to the central system — lose your phone and your data is safe. Log in from a new device and everything is there.

### Q: What if a team member doesn't have an Android phone?
A: PWT is Android-only for now. Anyone without an Android device can borrow a colleague's phone, log in with their own account and password, and enter their time. Their data stays theirs — the app switches context completely to their account.

### Q: Can PMs see summaries or just raw entries? What about multiple projects?
A: PMs see both — a summary dashboard with total hours rolled up by project, plus the ability to drill down to individual entries. This works even when PMs manage multiple projects and team members split time across several projects simultaneously.

### Q: App crashes in the middle of entering time — do I lose everything?
A: You'll lose the unsaved entry you were working on — that's the honest answer. All previously saved data is safe. Just reopen the app and re-enter. Tip: submit entries frequently rather than batch-entering at end of week, so a crash costs you minutes, not days.

<!-- coaching-notes-stage-3
- All 10 customer questions addressed with honest, specific answers
- Key design decisions confirmed:
  * Back-entry allowed but timestamped for audit trail
  * PM rejection includes comment for resubmission
  * Approved entries locked to team members; PMO can override
  * No cutoff for editing unapproved entries
  * Data storage scoped by role on device
  * Android-only with shared-device workaround
  * Holiday calendar managed by system admin
  * Crash tolerance: unsaved data lost, saved data survives
- No launch blockers identified — all answers consistent with the 4-role model
- Trade-off: no auto-save during entry (accepted for v1)
- Trade-off: Android-only with shared phone workaround (accepted)
-->

---

## Internal FAQ

### Q: Who builds and maintains this? What happens if they leave?
A: One dedicated software engineer builds and maintains PWT. The application is intentionally light, so a single person can handle it. Code documentation and standard cloud infrastructure access ensure it's not locked to one individual.

### Q: Where's the data stored? Who pays for hosting?
A: Data is stored on a cloud server. All devices sync to the central server — entries are recorded in real time across all roles. Cloud hosting cost is the only infrastructure expense, modest for <100 users. PMO and system administrators can export periodically for offline backups.

### Q: What happens if the server goes down?
A: Since data is synced to the cloud server, a server outage doesn't lose data. Devices reconnect and sync when service resumes.

### Q: How do we get people to actually use this instead of sticking with Excel?
A: PWT replaces the pain of emailed spreadsheets with a simpler workflow — notifications instead of reminders, one-tap approval instead of manual chasing. The value is immediate for everyone: team members stop getting chased, PMs stop consolidating files, PMO gets clean data without nagging.

### Q: What Android versions does it support?
A: The app targets the most common Android versions in use across the organization. Minimum supported version defined at development time based on the team's device landscape.

### Q: Does it work offline?
A: Yes. Team members can enter time offline on their phone. Data syncs to the cloud server when connectivity returns.

### Q: What's the realistic timeline?
A: PWT is a light application — one engineer can build and ship it. Timeline depends on scope but the feature set is well-defined: time entry, approval workflow, project/user management, reminders, and export.

### Q: What if company priorities shift? Who maintains it in maintenance mode?
A: The app is designed to be simple and low-maintenance. With a cloud backend and standard Android architecture, keeping it running requires minimal ongoing effort even without active feature development.

### Q: How do we test this before rolling out to everyone?
A: Deploy to a pilot group first. One project team uses it for a sprint. Validate the workflow, fix any issues, then roll out broadly. Cloud architecture means no data risk — pilot data and full rollout share the same system.

<!-- coaching-notes-stage-4
- Architecture: cloud server + Android clients, no complex backend
- Team: one engineer, intentionally light application
- Key risks acknowledged:
  * Single-person dependency (mitigated by documentation + standard access)
  * Android-only limitation (mitigated by shared-device workaround)
- Adoption strategy: pain replacement, not feature competition with Excel
- Deployment: phased pilot → full rollout
- Overall risk profile: low — well-scoped internal tool with clear user need
-->

---

## The Verdict

**Concept Strength:** PWT is a well-scoped internal tool addressing a real, everyday pain — Excel timesheets that get emailed around, forgotten, and mistrusted. The thinking is strongest where it matters most: roles are clearly defined, the approval workflow is simple, and the "light app" philosophy keeps scope realistic. This is not a moonshot — it's a practical replacement for a broken process, and that honesty gives the concept real credibility.

### Forged in Steel

- **Role model** — Four roles with clean boundaries and clear responsibilities
- **Pain point** — The Excel-to-email friction is specific, relatable, and urgent
- **Reminder system** — Holiday-aware push notifications address the real forgetfulness problem
- **Approval integrity** — Locking approved entries from edits preserves trust; PMO override handles edge cases
- **Honest answers** — Crash tolerance, no auto-save, Android-only limitations — all addressed transparently
- **Scope discipline** — Intentionally light, one engineer, focused feature set

### Needs More Heat

- **Technology stack** — Not discussed yet. Frontend framework, backend platform, database — decisions pending
- **UI/UX design** — Screens, navigation flow, admin dashboard layout — not designed
- **Timeline** — "Next month" for launch, but no phased milestone breakdown
- **Export specifics** — "Common formats" needs to be concrete (CSV? Excel? PDF?)
- **Backup plan** — Periodic exports acknowledged, but no structured recovery process defined

### Cracks in the Foundation

- **Single-person dependency** — The only real risk. One engineer building and maintaining means there's no buffer. Mitigations (documentation, standard access) help but don't eliminate it. Worth discussing whether a second person should at least understand the architecture.
- **No backup strategy** — "Export periodically" is acknowledged but not formalized. What's the recovery RTO if the cloud data is lost or corrupted?

### Bottom Line

PWT is ready to move forward. The concept is sound, the scope is realistic, and the customer questions held up under pressure. The two cracks are manageable — they're risks, not blockers. **Recommended next step:** create a PRD using this PRFAQ and distillate as input.

