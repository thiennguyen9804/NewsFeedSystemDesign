<!--
Sync Impact Report
Version change: 1.0.0 → 2.0.0 (MAJOR: removed automated testing requirement per project governance)
Modified principles:
- V. Behavior Is Verified at Boundaries → V. No Automated Tests
Added sections: None
Removed sections: Automated testing and integration test gates in Development and Quality Workflow
Follow-up TODO: Confirm the original ratification date.
-->

# News Feed System Design Constitution

## Core Principles

### I. Bounded Contexts Own Their Data
Each bounded context MUST own its persistence schema and cache keyspace. A module MUST NOT
join another module's tables or persist another module's ORM entities; cross-context references
MUST use identifiers. This keeps module ownership explicit and permits independent evolution.

### II. Module Communication Uses Explicit Contracts
Modules MUST interact only through published ports or domain events; internal implementation
details MUST remain private. Publishing and fanout MUST cross an asynchronous event or queue
abstraction, even when the initial adapter runs in-process. This limits coupling and supports
replacing infrastructure without rewriting domain behavior.

### III. Feed Semantics Preserve Correctness and User Preferences
Feeds MUST be returned in reverse-chronological order and paginated. Fanout and read-time
merging MUST honor applicable mute, block, and visibility settings. High-follower authors
MUST be handled without unbounded write fanout, using the documented hybrid push/pull approach
or an explicitly reviewed equivalent. These rules protect feed integrity and user controls.

### IV. Workloads Remain Bounded and Scalable
Feed timelines MUST have a configurable size limit, and feed retrieval MUST use pagination
and batched hydration rather than unbounded per-item lookups. Cache and queue implementations
MUST be accessed through replaceable interfaces. This bounds resource use while allowing
storage and delivery infrastructure to evolve.

### V. No Automated Tests
Automated tests MUST NOT be written in this repository. This includes unit tests, integration
tests, contract tests, end-to-end tests, and any other automated test suites or test files.
Verification is performed through architectural review, boundary inspection, and manual checks
only.

## Architecture and Security Constraints

Authentication and rate limiting MUST be enforced at the API edge, outside domain modules.
Modules MUST expose only their intended public ports and events. References crossing module
boundaries MUST be identifiers, not embedded foreign entities. Feed delivery MUST apply
visibility and relationship preferences before content is exposed. Infrastructure choices
MUST preserve these boundaries and support the documented modular-monolith evolution path.

## Development and Quality Workflow

Specifications, implementation plans, and code reviews MUST assess the principles relevant to
the change. Reviews MUST verify boundary ownership, contract usage, privacy filtering, and
adherence to the modular monolith architecture. Automated tests MUST NOT be added. Architectural
tradeoffs and deviations MUST be documented for review.

## Governance

This constitution takes precedence over conflicting project practices. Amendments MUST be
proposed with their rationale, affected principles, compatibility impact, and any required
migration steps, and MUST be reviewed and approved by project maintainers before adoption.
The constitution MUST be reviewed during specification, planning, and code review; violations
MUST be corrected or addressed through an approved amendment.

Versioning follows semantic versioning: MAJOR for backward-incompatible governance changes,
MINOR for new principles or materially expanded requirements, and PATCH for clarifications
that do not change obligations.

**Version**: 2.0.0 | **Ratified**: TODO(RATIFICATION_DATE): original adoption date not recorded | **Last Amended**: 2026-12-20
