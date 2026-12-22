# Feature Specification: Core Logic Unit, BDD (Cucumber), and k6 Load Testing Suite

**Feature Branch**: `004-testing-suite`

**Created**: 2026-12-22

**Status**: Draft

**Input**: User description: "I want 20% unit test to cover 80% core logic, a load test written in k6, and 20% of bdd test to cover 80% core logic using cucumber"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - High-Impact Unit Tests (20% Effort / 80% Core Logic) (Priority: P1)

As a developer, I want focused unit tests covering the core business logic of the News Feed system so that regressions in publishing, hybrid fanout, timeline capping, and feed hydration/pagination are caught quickly.

**Why this priority**: Core domain logic (fanout rules, filtering, timeline cap, reverse-chronological merge/pagination) carries the highest correctness risk.

**Independent Test**: Run `./mvnw test` and verify all unit tests pass and cover the core decision paths in `PostService`, `FanoutOrchestrator`, `FeedWriteService`, `FeedQueryService`, `SocialGraphService`, and `UserQueryService`.

**Acceptance Scenarios**:

1. **Given** `PostService.createPost`, **When** called with valid content vs blank content, **Then** valid posts persist, cache, and publish `PostPublished`, while blank content throws `IllegalArgumentException`.
2. **Given** `FanoutOrchestrator.onPostPublished`, **When** author is a celebrity vs normal user with muted/blocked followers, **Then** celebrity skips push fanout and normal user enqueues `FanoutPostToUser` only for eligible recipients.
3. **Given** `FeedWriteService.appendToTimeline`, **When** timeline exceeds `maxTimelineSize`, **Then** oldest entries are trimmed.
4. **Given** `FeedQueryService.getHydratedFeed`, **When** merging timeline + celebrity posts with cursor and limit, **Then** items are returned reverse-chronologically with muted/blocked filtered out and `next_cursor` set accurately.

---

### User Story 2 - Cucumber BDD Tests (20% Scenarios / 80% Core Flows) (Priority: P2)

As a developer/QA, I want Cucumber BDD feature files and step definitions covering the end-to-end publishing and retrieval flows so that system behavior is verified against acceptance scenarios.

**Why this priority**: BDD scenarios validate edge auth, rate limiting, async fanout, and feed retrieval together in a running Spring context.

**Independent Test**: Run `./mvnw test` (Cucumber JUnit 5 suite) and verify all `.feature` scenarios pass.

**Acceptance Scenarios**:

1. **Given** an authenticated user, **When** they publish a post via `POST /v1/me/feed`, **Then** they receive `201 Created` and eligible followers see it in `GET /v1/me/feed`.
2. **Given** a user exceeding the edge rate limit or missing auth, **When** calling `POST /v1/me/feed`, **Then** `429` or `401` is returned.

---

### User Story 3 - k6 Load Test for Feed Read & Write Paths (Priority: P3)

As a performance engineer, I want a k6 load test script exercising `POST /v1/me/feed` and `GET /v1/me/feed` so that throughput, latency (p95), and error rates under load can be measured.

**Why this priority**: Validates non-blocking write path and bounded read path under concurrent traffic.

**Independent Test**: Run `k6 run load-tests/feed-load.js` against a running local instance and verify thresholds pass.

**Acceptance Scenarios**:

1. **Given** a running News Feed service, **When** `k6 run load-tests/feed-load.js` executes, **Then** virtual users publish posts and fetch paginated feeds with `p(95) < 500ms` and `< 1%` unexpected errors.

### Edge Cases

- What happens when `k6` hits the per-user rate limit (`429`)? The load test should use distinct virtual-user tokens or account for `429` if testing rate-limit behavior.
- What happens when Cucumber runs async `@EventListener` (`FanoutOrchestrator`)? Step definitions must await async completion (e.g., short polling/Awaitility) before asserting timeline state.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Unit tests MUST cover core logic in `PostService`, `FanoutOrchestrator`, `FeedWriteService`, `FeedQueryService`, `SocialGraphService`, and `UserQueryService` using JUnit 5 and Mockito.
- **FR-002**: Cucumber BDD tests MUST include `.feature` files and Spring-integrated step definitions for `POST /v1/me/feed` (publish, auth, rate limit) and `GET /v1/me/feed` (pagination, celebrity merge, mute/block filtering).
- **FR-003**: A k6 load test script (`load-tests/feed-load.js`) MUST exercise both `POST /v1/me/feed` and `GET /v1/me/feed` with configurable VUs, duration, and p95 latency/error thresholds.

### Key Entities *(include if feature involves data)*

- **Feature Scenarios**: Gherkin `.feature` files under `src/test/resources/features/`.
- **k6 Script**: `load-tests/feed-load.js`.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: `./mvnw test` executes both JUnit 5 unit tests and Cucumber BDD scenarios with 100% pass rate.
- **SC-002**: Core logic branches (hybrid fanout, mute/block filtering, timeline cap, cursor pagination) are covered by unit tests.
- **SC-003**: `k6 run load-tests/feed-load.js` completes with `p(95) < 500ms` and `< 1%` error rate.

## Assumptions

- **Constitution Note**: Project constitution `v2.0.0` currently prohibits automated tests (`V. No Automated Tests`). Constitution MUST be amended via `/speckit-constitution` before implementing this specification.
