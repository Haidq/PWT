---
title: "PRFAQ Distillate: bmad01"
type: llm-distillate
source: "prfaq-bmad01.md"
created: "2026-05-13T06:00:00.000Z"
purpose: "Token-efficient context for downstream PRD creation"
---

## Concept Overview

- Internal Android time-tracking app for Shanghai Qizhi Intelligence (<100 users)
- Name: PWT (Project Working Time)
- Replaces Excel-based timesheets emailed around — real-time entry, approval, and reporting
- Intentionally light application, single engineer to build and maintain

## Role Model

- **Team Member:** Enters time against assigned projects, gets push reminders (no weekends/holidays)
- **Project Manager:** Approves/rejects entries with comments, sees summaries + details per project
- **PMO Manager:** Creates projects with codes, assigns members to projects, manages roles/permissions, exports data
- **System Administrator:** Full unrestricted access, manages holiday calendar, oversees entire system

## Key Design Decisions (Confirmed)

- Back-entry allowed for missed days, but system timestamps the actual entry time
- PM rejection includes a comment; team member edits and resubmits
- Once PM approves, team member cannot edit — PMO manager must correct
- No cutoff for editing unapproved entries
- Data on device scoped by role (own entries / managed projects / full data)
- Cloud server holds authoritative dataset; all devices sync to it
- Offline entry supported; syncs when connectivity returns
- Android-only; non-Android users borrow a device and log in with their own account
- Holiday calendar managed by System Admin (national + company-specific days)
- Auto-save during entry: NOT in v1 (accepted trade-off — crash loses current entry, saved data survives)

## Data & Infrastructure

- Cloud-hosted server (no on-premise)
- Modest hosting costs for <100 users
- PMO and Sys Admin can export data periodically for offline backup
- Reports filterable by project, person, day, month

## Scope Signals

- **In scope (v1):** Time entry, push reminders (holiday-aware), 4-role approval workflow, project/user management, data export
- **Not in scope (v1):** iOS support, auto-save, real-time collaborative editing
- **Accepted trade-offs:** Android-only with shared-phone workaround, no auto-save on crash, single-person maintenance

## Resourcing

- One dedicated software engineer to build and maintain
- Code documentation and standard cloud access from day one (bus-factor mitigation)
- Phased rollout: pilot group first, then full organization

## Open Questions / Needs More Heat

- Specific technology stack (frontend framework, backend, database) — not discussed
- UI/UX screens and navigation flow — not designed yet
- Exact rollout timeline and milestones — not pinned down
- Export format details (CSV? Excel? PDF?) — mentioned but not specified
- Backup/recovery process beyond periodic exports — not defined
- What "common Android versions" means — needs device landscape survey

## Verdict Findings

- **Forged in steel:** Role model, pain point (Excel replacement), reminder system, honest crash/audit answers, realistic lightweight scope
- **Needs more heat:** Tech stack, UI/UX design, timeline, export formats, backup plan
- **Cracks:** Single-person dependency (documented, accepted), no structured backup strategy
