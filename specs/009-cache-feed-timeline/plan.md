# Implementation Plan: Cache-Backed Feed Timeline

**Branch**: `009-cache-feed-timeline` | **Date**: 2026-12-25 | **Spec**: [spec.md](spec.md)

## Summary

Move timeline reads and writes in `FeedQueryPort` and `FeedWritePort` from `TimelineEntryRepository` to the existing cache abstraction. Keep owner timelines ordered newest-first and bounded by the configured maximum. Apply cursor and page bounds to cached entries while preserving hydration, visibility filtering, celebrity-post retrieval, and public feed responses.

## Technical Context

**Language/Version**: Java 25

**Primary Dependencies**: Spring Boot 4.2.1, Spring Data JPA for non-timeline data, existing `CacheClient` abstraction

**Storage**: Owner timeline entries in cache only; posts and other module data retain existing persistence

**Testing**: JUnit 5, Mockito unit tests under `src/test/java`, existing root-located Cucumber suite

**Target Platform**: Linux server

**Project Type**: Spring modular-monolith web service

**Performance Goals**: Timeline lookup and mutation operate only on an owner's bounded cached timeline; feed retrieval remains limited to the requested page plus one entry for `hasMore`

**Constraints**: No timeline database reads or writes; no cache-miss database fallback; retain cursor and max-size semantics; surface cache errors; atomic updates per owner; preserve bounded-context and replaceable-cache-interface principles

**Scale/Scope**: One cached timeline per owner, bounded by existing `newsfeed.feed.max-timeline-size` (default 1000); feed page default 20, maximum 100

## Constitution Check

- **I. Bounded Contexts Own Their Data**: PASS — the feed module owns its timeline cache keyspace and stores only post identifiers and timestamps.
- **II. Module Communication Uses Explicit Contracts**: PASS — fanout and feed retrieval continue through published ports; cache access stays behind the cache abstraction.
- **III. Feed Semantics Preserve Correctness and User Preferences**: PASS — retain reverse-chronological ordering, pagination, and visibility filtering.
- **IV. Workloads Remain Bounded and Scalable**: PASS — per-owner cache size and page-size-plus-one retrieval remain bounded; cache remains accessed through an interface.
- **V. Targeted Testing & Root-Located Suites**: PASS — add focused unit tests under `src/test/java`; existing Cucumber suite stays at repository root.

**Gate result**: PASS. No constitution violations identified.

## Project Structure

### Documentation

```text
specs/009-cache-feed-timeline/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── tasks.md
```

### Source Code

```text
src/main/java/com/example/newsfeedsystemdesign/
├── modules/feed/
│   ├── FeedQueryPort.java
│   ├── FeedWritePort.java
│   └── TimelineEntryRepository.java
└── shared/
    └── CacheClient.java

src/test/java/com/example/newsfeedsystemdesign/modules/feed/
├── FeedQueryServiceTest.java
└── FeedWriteServiceTest.java
```

**Structure Decision**: Keep changes in the existing feed module and use the shared cache interface. Timeline repository methods remain available only to unrelated or transitional callers if any; both feed ports must stop invoking them.

## Phase 0: Outline & Research

- Confirm existing cache API and determine how timeline values can be retrieved as a typed value.
- Define safe bounded timeline update behavior for concurrent fanout writes.
- Confirm that post hydration and celebrity pull queries remain unchanged.
- Record cache miss, cache error, and existing database timeline-data behavior.

## Phase 1: Design & Contracts

- Model an owner timeline as a bounded, newest-first collection of timeline references, with post ID and creation timestamp.
- Keep cache representation feed-owned and independent of post ORM entities.
- Extend `CacheClient` with `update(key, type, initialValue, mutation)` using a typed initializer and mutation function; implement it with `ConcurrentHashMap.compute` in the current in-memory adapter.
- No public HTTP/API contract changes; existing feed request and response schemas remain unchanged.
- Document commands and expected outcomes in `quickstart.md`.

## Risks

- The current cache adapter is in-memory and volatile. Under the specified cache-miss behavior, restarts or process-local cache loss produce empty timeline portions until entries are written again.
- Concurrent fanout writes for the same owner must not overwrite one another or violate the configured size bound. Cache mutation semantics must prevent lost updates.
- A repository-backed timeline table may contain old entries that are intentionally not restored when cache is empty; migration/backfill is out of scope unless product requirements change.
