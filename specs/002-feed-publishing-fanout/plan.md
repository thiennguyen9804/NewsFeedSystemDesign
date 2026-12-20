# Implementation Plan: Feed Publishing & Fanout Flow

**Branch**: `002-feed-publishing-fanout` | **Date**: 2026-12-20 | **Spec**: [spec.md](file:///home/hayashing/IdeaProjects/NewsFeedSystemDesign/specs/002-feed-publishing-fanout/spec.md)

**Input**: Feature specification from `/specs/002-feed-publishing-fanout/spec.md`

## Summary

Implement the Feed Publishing & Fanout Flow (`docs/ARCHITECTURE.md` Section 4.A) as a Spring Boot 4.2.1 / Spring Modulith 2.2.0 modular monolith: Edge `POST /v1/me/feed` with auth + configurable rate limiting (default 10/min/user), `Post` module persistence + cache + `PostPublished` event, `Fanout` module hybrid push/pull (configurable celebrity threshold, default 10,000) + `UserQueryPort` filtering + `FanoutPostToUser` queue workers writing to `FeedWritePort` (configurable timeline cap, default 1,000), and async `Notification` dispatch.

## Technical Context

**Language/Version**: Java 25, Spring Boot 4.2.1, Spring Modulith 2.2.0
**Primary Dependencies**: `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-modulith-starter-core`, `spring-modulith-starter-jpa`, `lombok`, H2
**Storage**: H2 (JPA) per-module tables + in-memory `CacheClient` / `EventBus` / `MessageQueue` adapters behind replaceable interfaces
**Testing**: None (per Constitution v2.0.0: no automated tests)
**Target Platform**: JVM / Linux server
**Project Type**: Modular Monolith (Spring Modulith)
**Performance Goals**: Non-blocking `POST /v1/me/feed` (`201 Created` returns before async fanout/notification)
**Constraints**: Zero cross-module DB joins; no direct internal imports between modules; ID-only cross-module references; OpenAPI models in `com.example.newsfeed.contracts.model`
**Scale/Scope**: 6 modules (`identity`, `social-graph`, `post`, `fanout`, `feed`, `notification`) + `shared` + `edge`

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I. Bounded Contexts Own Their Data**: PASS — Each module owns its JPA entities/repositories and cache keys; cross-module references use string IDs only.
- **II. Module Communication Uses Explicit Contracts**: PASS — Modules communicate only via public ports (`PostCommandPort`, `SocialGraphPort`, `UserQueryPort`, `FeedWritePort`) and domain events (`PostPublished`, `FanoutPostToUser`).
- **III. Feed Semantics Preserve Correctness and User Preferences**: PASS — Fanout filters muted/blocked/restricted recipients via `UserQueryPort` and skips push for celebrity authors.
- **IV. Workloads Remain Bounded and Scalable**: PASS — `FeedWritePort` enforces configurable max timeline size (default 1,000); Edge enforces configurable per-user rate limit (default 10/min).
- **V. No Automated Tests**: PASS — No test files or test suites planned.

## Project Structure

### Documentation (this feature)

```text
specs/002-feed-publishing-fanout/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── tasks.md
```

### Source Code (repository root)

```text
src/main/java/com/example/newsfeed/
├── edge/                  # API Gateway / Edge: FeedController (POST /v1/me/feed), RateLimiter
├── shared/                # EventBus, MessageQueue, CacheClient, Clock, IdGenerator abstractions + in-memory adapters
└── modules/
    ├── identity/          # UserProfile, UserSettings, UserQueryPort
    ├── socialgraph/       # Relationship, SocialGraphPort (followers, celebrity check)
    ├── post/              # PostEntity, PostCommandPort, PostPublished emitter
    ├── fanout/            # PostPublished listener, hybrid push/pull, FanoutPostToUser worker
    ├── feed/              # TimelineEntryEntity, FeedWritePort (capped timeline)
    └── notification/      # PostPublished async listener, NotificationLogEntity
```

**Structure Decision**: Spring Modulith package-per-module layout under `src/main/java/com/example/newsfeed/modules/`, with `edge/` at the API boundary and `shared/` for infrastructure abstractions.

## Complexity Tracking

No constitution violations.
