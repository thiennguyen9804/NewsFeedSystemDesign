# Implementation Plan: Feed Retrieval Flow (Read & Hydration)

**Branch**: `003-feed-retrieval-hydration` | **Date**: 2026-12-20 | **Spec**: [spec.md](file:///home/hayashing/IdeaProjects/NewsFeedSystemDesign/specs/003-feed-retrieval-hydration/spec.md)

**Input**: Feature specification from `/specs/003-feed-retrieval-hydration/spec.md`

## Summary

Implement `GET /v1/me/feed?cursor=<optional>&limit=<optional>` at the API edge and `FeedQueryPort.getHydratedFeed(userId, cursor, limit)` in the `feed` module, merging pre-computed `TimelineEntry` records with recent celebrity posts (via `SocialGraphPort` + `PostQueryPort`), filtering muted/blocked/restricted authors via `UserQueryPort`, and batch-hydrating `HydratedFeedItem`s with ISO-8601 cursor pagination.

## Technical Context

**Language/Version**: Java 25, Spring Boot 4.2.1, Spring Modulith 2.2.0
**Primary Dependencies**: `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `lombok`, H2
**Storage**: H2 (JPA) + in-memory `CacheClient`
**Testing**: None (per Constitution v2.0.0: no automated tests)
**Target Platform**: JVM / Linux server
**Project Type**: Modular Monolith (Spring Modulith)
**Performance Goals**: Batched post and author lookups; no N+1 queries
**Constraints**: Zero cross-module DB joins; ID-only cross-module references; `@NamedInterface` on public ports
**Scale/Scope**: Extends `identity`, `socialgraph`, `post`, `feed`, and `edge`

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I. Bounded Contexts Own Their Data**: PASS — `feed` reads only its `TimelineEntryRepository` and calls `PostQueryPort`, `UserQueryPort`, `SocialGraphPort` for foreign data.
- **II. Module Communication Uses Explicit Contracts**: PASS — Uses explicit ports (`FeedQueryPort`, `PostQueryPort`, `UserQueryPort`, `SocialGraphPort`).
- **III. Feed Semantics Preserve Correctness and User Preferences**: PASS — Reverse-chronological order, ISO-8601 cursor pagination, mute/block/visibility filtering, and read-time celebrity merge.
- **IV. Workloads Remain Bounded and Scalable**: PASS — `limit` bounded (default 20, max 100); batched hydration.
- **V. No Automated Tests**: PASS — No test files or test suites planned.

## Project Structure

### Documentation (this feature)

```text
specs/003-feed-retrieval-hydration/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── tasks.md
```

### Source Code (repository root)

```text
src/main/java/com/example/newsfeedsystemdesign/
├── edge/FeedController.java                   # Add GET /v1/me/feed
└── modules/
    ├── identity/UserEntity.java, UserRepository.java, UserQueryPort.java   # Batch author lookup
    ├── socialgraph/SocialGraphPort.java                                    # Followed celebrity IDs
    ├── post/PostQueryPort.java, PostRepository.java                        # Batch posts + recent by authors
    └── feed/FeedQueryPort.java                                             # Merge, filter, paginate, hydrate
```

**Structure Decision**: Extends existing Spring Modulith packages without introducing new modules.

## Complexity Tracking

No constitution violations.
