---
name: Feature Request / User Story
about: Propose a new report, enhancement, or Scrum backlog task
title: "[FEATURE] "
labels: ["enhancement"]
assignees: ""
---

## User Story
**As a** [role, e.g., developer / Scrum Master / end user],  
**I want** [goal or capability],  
**So that** [business or coursework value].

## Functional Requirements Covered
- Related Report ID(s) (if applicable): (e.g., Reports 1–6, N/A)
- Story Points Estimate: (e.g., 2, 3, 5, 8)

## Acceptance Criteria
- [ ] Implementation follows project architecture (`Repository`, `Record`, `ReportParameters`).
- [ ] Parameterized SQL queries prevent SQL injection and handle `NULL` values safely.
- [ ] JUnit 5 unit tests (`*Test`) and integration tests (`*IT`) pass via `mvn verify`.
- [ ] Documentation (`README.md` / Javadoc) is updated if applicable.

## Technical Notes / Proposed Approach
Outline any new classes, SQL queries, or workflow changes required.
