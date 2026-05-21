---
stepsCompleted:
  - step-01-init
  - step-02-discovery
  - step-02b-vision
  - step-02c-executive-summary
  - step-03-success
  - step-04-journeys
  - step-05-domain
  - step-06-innovation
  - step-07-project-type
  - step-08-scoping
  - step-09-functional
  - step-10-nonfunctional
  - step-11-polish
releaseMode: phased
inputDocuments:
  - prfaq-bmad01.md
  - prfaq-bmad01-distillate.md
documentCounts:
  briefs: 0
  research: 0
  brainstorming: 0
  projectDocs: 0
classification:
  projectType: mobile_app
  domain: general
  complexity: low
  projectContext: greenfield
workflowType: 'prd'
---

# Product Requirements Document - bmad01

**Author:** Team1
**Date:** 2026-05-13

## Executive Summary

PWT (Project Working Time) is an internal Android application for Shanghai Qizhi Intelligence that replaces Excel-based project time tracking with a structured mobile workflow. The app serves <100 users across four roles — Team Member, Project Manager, PMO Manager, and System Administrator — each with clearly scoped permissions and responsibilities.

The core problem is not that Excel is cumbersome; it's that the existing process has no natural enforcement mechanism. Team members forget to log hours, PMs chase spreadsheets, and data integrity degrades with every manual edit. PWT solves this with push reminders that respect weekends and holidays, a one-tap entry and approval flow, and a cloud server that holds the authoritative dataset. The app requires a network connection — online-only — keeping the architecture simple and maintenance low.

### What Makes This Special

PWT's advantage over generic time-tracking tools is that its four-role model mirrors the actual reporting structure at Shanghai Qizhi Intelligence. No configuration, no workarounds — the app maps directly to the organization. The system administrator manages the holiday calendar centrally, PMO assigns projects to specific members, and PMs see both summary rollups and individual entries across multiple projects simultaneously.

### Project Classification

- **Project Type:** Android mobile application
- **Domain:** General business (internal productivity tool)
- **Complexity:** Low — straightforward CRUD with approval workflow, <100 users, online-only, no regulatory compliance
- **Project Context:** Greenfield — new development replacing an ad-hoc Excel process

## Success Criteria

### User Success

- Team members submit time entries daily without requiring PM reminders — push notifications drive the habit
- PMs can review, approve, or reject entries with comments in a single session, no chasing spreadsheets
- PMs see summary rollups and individual entries across multiple projects simultaneously
- PMO managers can create projects, assign PMs, and verify data accuracy from a centralized view

### Business Success

- Time tracking data is more accurate and reliable compared to emailed Excel files — fewer manual errors, timestamps providing an honest audit trail
- PMs and PMO managers can track project time spending without manual consolidation
- One dedicated engineer builds and maintains the app — infrastructure cost is limited to cloud hosting

### Technical Success

- Online-only Android app with cloud server — no offline sync complexity
- Cloud server holds authoritative dataset; all devices read and write in real time
- Data export available in common formats for finance and reporting needs

### Measurable Outcomes

- Target: 80%+ daily time entry compliance within the first month of rollout
- Team members can submit an entry in under 30 seconds from notification to submission
- PM can review and approve a week's worth of entries for their team in under 10 minutes

## User Journeys

### Xiaoqin — Team Member (Software Developer)

Xiaoqin develops software for customers every day. His time tracking journey starts when his phone buzzes with a PWT notification at the end of the workday: "Time to log your hours for today."

He taps the notification and sees his assigned projects. He selects the project he worked on, enters hours, adds a brief note. If he split time across multiple projects, he allocates accordingly. He taps Submit — data syncs to the cloud instantly.

**Edge case — missed entry:** Xiaoqin can go back and log time for any past date. The system records the actual submission timestamp, providing an honest audit trail.

**Edge case — rejected entry:** If Jiawei rejects an entry with a comment, Xiaoqin sees the reason, corrects the entry, and resubmits. No email or face-to-face chasing needed.

**Resolution:** Friday comes and no one chased Xiaoqin. His time log is accurate because he logged daily. A simple habit, not an administrative burden.

### Jiawei — Project Manager

Jiawei connects the project team with the customer, tracks project status, holds meetings, and reviews documents. His PWT journey starts on Friday morning — time to review the week.

He opens the PM dashboard and sees a summary: total hours by project, pending approvals grouped by team member. Xiaoqin and the rest of the team have already submitted. He reviews each entry: if accurate, one-tap approve. If something is wrong, he taps Reject with a comment explaining why.

**Resolution:** A process that used to take 30-60 minutes of chasing spreadsheets now takes 10 minutes. Jiawei closes the week with complete, accurate data and more time for actual project work.

### Owen — PMO Manager

Owen monitors all projects with the PMs, organizes monthly review meetings, submits project reports to the CEO, and checks whether any project is running over its time budget.

**Monthly process:** He opens PWT and sees all projects across the organization — hours logged, burn rates, comparisons against budgeted estimates. He spots that Project Alpha has burned 85% of estimated hours with two weeks remaining — a red flag that surfaces automatically rather than waiting for a PM to raise it in a meeting.

He exports the data filtered by project and month, generating a clean report for the CEO. The monthly PM review meeting shifts from chasing updates to strategic discussion — Owen brings hard numbers on which projects are on track, over budget, or under-resourced.

**Resolution:** Reporting that took 3-4 days of email chasing now takes Owen an hour. PMs get better feedback, and the CEO gets accurate, timely reports.

### Rella — System Administrator

Rella manages the basic information for all users — names, roles, assignments. She also sets the holiday schedule and other foundational data.

**Onboarding a new user:** Rella logs into the admin panel, creates the user profile, assigns name and role, and links them to the appropriate projects. Done in under two minutes.

**Holiday setup:** Before a holiday period, Rella opens the holiday calendar and adds company-specific dates — national holidays plus any organization-specific off days. The reminder engine automatically skips these for all team members.

**User changes:** When a PM leaves, Rella deactivates their account and reassigns projects to the replacement. Seamless transition — no disruption for team members.

**Resolution:** PWT runs itself day-to-day. Rella's involvement is limited to initial setup, user lifecycle changes, and keeping the calendar current.

### Journey Requirements Summary

- Push notifications with holiday-aware scheduling
- Project assignment to specific team members
- Time entry with date selection (back-entry allowed, timestamped)
- PM dashboard: summary rollups + individual entries
- Approval/rejection workflow with comments
- Role-based data visibility (own entries / managed projects / full access)
- Reporting and export filtered by project, person, day, month
- Admin user creation, role assignment, and user deactivation
- Holiday calendar management
- Project budget monitoring (hours vs. estimate)

## Mobile App Specific Requirements

### Project-Type Overview
PWT is an Android-native mobile application for <100 internal users at Shanghai Qizhi Intelligence. Online-only, distributed via APK sideloading. Push notifications drive daily time entry compliance.

### Technical Architecture Considerations
- **Platform:** Android-native (Kotlin/Java)
- **Network:** Online-only — all data read/write goes through cloud server API
- **Authentication:** Login with credentials managed by the system administrator
- **Push Notifications:** Firebase Cloud Messaging for daily entry reminders, holiday-aware (calendar managed by system admin)
- **Distribution:** APK sideloading — no Play Store deployment
- **Data Storage:** Cloud server (authoritative dataset), no local persistence beyond temporary session state

### Device Permissions
- Notification access (for push reminders)
- Network access (online-only requirement)

### Push Strategy
- Daily reminders on weekdays, skipping weekends and company holidays
- Holiday calendar configurable by system administrator
- Notification opens directly to time entry form

### Distribution & Deployment
- APK distributed via company file share or internal channel
- Version updates delivered as new APK builds
- No Play Store or MDM dependency

### Implementation Considerations
- Minimum Android version to be determined based on device survey of target users
- Simple login screen (no OAuth/SSO for v1 unless needed)
- CI/CD pipeline to build and sign APK for distribution

## Project Scoping & Phased Development

### Strategy & Philosophy

**MVP Approach:** Problem-solving MVP — deliver the minimum workflow (entry → approval → export) that replaces the broken Excel process. The core insight is that the reminder system and approval chain are the essential value; everything else is enhancement.

**Resource Requirements:** One dedicated software engineer for build and maintenance. Cloud hosting as the only infrastructure cost.

### MVP Feature Set (Phase 1)

**Core User Journeys Supported:**
- Xiaoqin (Team Member) — daily time entry via push reminder
- Jiawei (PM) — review, approve, reject entries
- Owen (PMO) — create projects, assign PMs, export data

**Must-Have Capabilities:**
- Android app with login
- Time entry with date selection (back-entry allowed, timestamped)
- Push reminders on weekdays only (skip weekends and holidays)
- PM approval/rejection workflow with comments
- PM dashboard: summary rollups + individual entries by project
- PMO project creation and PM assignment; PM assigns team members
- Data export filtered by project, person, day, month
- Online-only (cloud server API)
- APK sideloading distribution

### Growth Features (Post-MVP)

**Phase 2:**
- System Administrator role with full permissions
- Holiday calendar configuration by system admin
- Role and permission refinements

**Phase 3 (Expansion):**
- iOS support
- Reporting dashboard enhancements
- Auto-save during entry

### Risk Mitigation Strategy

**Technical Risks:** APK sideloading requires manual updates by users — mitigated by keeping releases infrequent and communicating updates clearly. One engineer means bus-factor risk — mitigated by code documentation and standard cloud infrastructure.

**Adoption Risks:** Users accustomed to Excel may resist change — mitigated by the reminder system (no extra effort to log) and PM enforcement (approval workflow replaces chasing).

**Resource Risks:** Single engineer is the only dependency — growth features will wait if bandwidth is limited. MVP scope is sized to fit one person.

## Functional Requirements

### Authentication & Access

- FR1: All users can log in with their credentials
- FR2: The system enforces role-based access (Team Member, PM, PMO Manager, System Administrator)
- FR3: The System Administrator can create, update, and deactivate user accounts

### Time Entry

- FR4: Team Members can view their assigned projects
- FR5: Team Members can enter working hours against a project for a specific date
- FR6: Team Members can split time across multiple projects on the same day
- FR7: Team Members can add a note to each time entry
- FR8: Team Members can submit time entries for approval
- FR9: Team Members can edit unapproved entries
- FR10: Team Members can enter time for past dates (back-entry); the system records the actual submission timestamp
- FR11: Once an entry is approved, the Team Member cannot modify it

### Approval Workflow

- FR12: PMs can view pending time entries grouped by team member
- FR13: PMs can approve time entries
- FR14: PMs can reject time entries with a comment
- FR15: PMs can view summary rollups and individual entries across projects
- FR16: Team Members can view rejection comments, edit, and resubmit
- FR17: PMO Managers can override and correct approved entries

### Project Management

- FR18: PMO Managers can create projects with codes
- FR19: PMO Managers can assign PMs to specific projects
- FR20: PMs can assign team members to the projects they manage
- FR21: PMs can view data for the projects they manage
- FR22: PMO Managers can view all projects across the organization

### Notifications

- FR23: The system sends daily push reminders to Team Members on weekdays
- FR24: Reminders skip weekends and company holidays
- FR25: Tapping the notification opens the time entry form

### Reporting & Export

- FR26: PMO Managers can export time data filtered by project, person, day, and month
- FR27: PMs can export time data for the projects they manage

### Administration

- FR28: System Administrators can manage the holiday calendar (add/edit/remove dates)
- FR29: System Administrators have unrestricted access to all system data

## Non-Functional Requirements

### Performance

- NFR1: App loads and displays login within 3 seconds on a standard network connection
- NFR2: Time entry submission completes within 2 seconds
- NFR3: PM dashboard loads with summary data within 3 seconds
- NFR4: Data export generates within 5 seconds for a month of data

### Security

- NFR5: All data transmitted between app and server is encrypted in transit (HTTPS/TLS)
- NFR6: Passwords are stored using industry-standard hashing
- NFR7: Role-based access control is enforced server-side, not only in the UI
- NFR8: Session tokens expire after a defined period of inactivity
