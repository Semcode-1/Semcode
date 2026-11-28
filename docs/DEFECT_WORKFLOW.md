# Semcode Defect Management & Triage Workflow

## 1. Purpose
This document defines the formal bug tracking, triage, and resolution workflow followed by the Semcode Scrum team for the Population Reporting System (SET09803).

---

## 2. Defect Lifecycle States

| Stage | GitHub Status / Label | Responsible Role | Action Required |
|---|---|---|---|
| **1. Logged** | `Open` + `bug` label | Developer / Tester | Log defect using `.github/ISSUE_TEMPLATE/bug_report.md` with steps to reproduce and expected vs. actual behaviour. |
| **2. Triaged** | `Open` + Assigned + Sprint Milestone | Scrum Master / Team | Verify reproducibility, assign severity (`Critical`–`Low`), prioritise in Sprint Backlog, and assign a developer. |
| **3. In Progress** | Branch `fix/<issue-id>-<short-name>` | Assigned Developer | Create a fix branch from `develop`, implement the fix, and write a regression unit/integration test. |
| **4. In Review** | Open Pull Request -> `develop` | Reviewer / CI Pipeline | Open PR using `.github/pull_request_template.md` with `Closes #<issue-id>`. Confirm **Java and Docker CI** passes (`mvn clean verify`). |
| **5. Verified & Closed** | `Closed (Completed)` | Scrum Master / Reviewer | Merge approved PR into `develop`. GitHub automatically closes the linked bug issue upon merge. |

---

## 3. Branching & Commit Rules for Bug Fixes
- **Base Branch:** All defect fix branches must branch off **`develop`** (or `master` only for urgent `hotfix/*` production defects).
- **Naming Convention:** `fix/<issue-number>-<brief-description>` (e.g., `fix/37-country-name-filter`).
- **Regression Testing:** Every bug fix PR must include at least one JUnit 5 test (`*Test.java` or `*IT.java`) proving the defect is resolved and cannot regress.
- **Automated Closure:** Every PR resolving a bug must include `Closes #<issue-number>` in its description so the issue audit trail is linked directly to the merged commit.

---

## 4. Defect Triage Diagram

```text
[Defect Discovered]
        │
        ▼
[Log Issue via Bug Template] ──► (Label: bug)
        │
        ▼
[Sprint Triage & Assignment] ──► (Assign Developer & Milestone)
        │
        ▼
[Create fix/* Branch from develop]
        │
        ▼
[Implement Fix + Regression Tests] ──► (Verify locally: mvn clean verify)
        │
        ▼
[Open PR into develop with "Closes #<id>"]
        │
        ├──► [CI Fails] ──► Fix & Push Update
        │
        ▼ [CI Passes + Peer Review Approved]
[Merge PR into develop] ──► [GitHub Auto-Closes Bug Issue]
```
