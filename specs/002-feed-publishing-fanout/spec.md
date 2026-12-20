# Feature Specification: Feed Publishing & Fanout Flow

**Feature Branch**: `002-feed-publishing-fanout`

**Created**: 2026-12-20

**Status**: Draft

**Input**: User description: "I want to implement ### A. Feed Publishing & Fanout Flow in @docs/ARCHITECTURE.md"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Publish Post at API Edge & Persist in Post Module (Priority: P1)

As an authenticated user, I want to publish a post (`content` and optional `media_urls`) via `POST /v1/me/feed` so that my post is validated, persisted, cached, and emits a `PostPublished` domain event.

**Why this priority**: Post creation is the entry point of the write path; without it, no fanout or notification can occur.

**Independent Test**: Send `POST /v1/me/feed` with a valid `auth_token` and `CreatePostRequest`, then verify `201 Created` (`post_id`, `created_at`), Post persistence/cache entry, and `PostPublished` event emission.

**Acceptance Scenarios**:

1. **Given** an authenticated user within rate limits, **When** `POST /v1/me/feed` is called with valid `content`, **Then** the Edge authenticates the token, enforces rate limiting, calls `PostCommandPort.createPost`, and returns `201 Created` with `post_id` and `created_at`.
2. **Given** an unauthenticated or rate-limited request, **When** `POST /v1/me/feed` is called, **Then** the Edge rejects the request with `401` or `429` `ErrorResponse` before invoking any domain module.

---

### User Story 2 - Hybrid Fanout Orchestration & Timeline Delivery (Priority: P2)

As a follower of a normal-follower-count author, I want newly published posts to be asynchronously pushed into my timeline index while honoring my mute/block/visibility preferences, and high-follower (celebrity) authors skipped from push fanout.

**Why this priority**: Hybrid fanout prevents hotkey overload for celebrities while keeping normal-user feed reads fast.

**Independent Test**: Emit `PostPublished` for a normal author and verify `FanoutPostToUser` tasks are enqueued for eligible followers and appended to their timeline via `FeedWritePort`; emit `PostPublished` for a celebrity author and verify push fanout is skipped.

**Acceptance Scenarios**:

1. **Given** a `PostPublished` event for a non-celebrity author, **When** the Fanout module processes it, **Then** it queries `SocialGraphPort` for followers, queries `UserQueryPort` to filter muted/blocked/restricted recipients, and enqueues `FanoutPostToUser` tasks.
2. **Given** a `FanoutPostToUser` message, **When** a Fanout worker consumes it, **Then** it appends `{ post_id, created_at }` to the recipient's timeline via `FeedWritePort` and trims entries beyond the configurable max timeline size.
3. **Given** a `PostPublished` event for a celebrity author, **When** the Fanout module processes it, **Then** push fanout is skipped so posts are merged at read time.

---

### User Story 3 - Async Post Notification Dispatch (Priority: P3)

As a friend/follower, I want to receive an asynchronous notification when a followed author publishes a post, without blocking the post publishing response.

**Why this priority**: Notifications enhance engagement and run fire-and-forget alongside fanout.

**Independent Test**: Emit `PostPublished` and verify the Notification module consumes it asynchronously and records a notification dispatch log.

**Acceptance Scenarios**:

1. **Given** a `PostPublished` event, **When** the Notification module consumes it, **Then** it dispatches push notifications asynchronously without blocking `POST /v1/me/feed`.

### Edge Cases

- What happens when `content` is empty or invalid? Edge/Post validation rejects with `400` `ErrorResponse` and does not persist or emit `PostPublished`.
- What happens when a recipient's timeline exceeds the configurable max size? `FeedWritePort` trims the oldest entries so timeline size stays bounded.
- What happens when an author has zero followers? Fanout completes cleanly without enqueueing `FanoutPostToUser` tasks.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Edge layer MUST authenticate `auth_token` and enforce per-user rate limiting on `POST /v1/me/feed` before calling `PostCommandPort.createPost(userId, content, mediaUrls)`.
- **FR-002**: Post module MUST validate content, persist `Post`, write to Post Cache, and emit `PostPublished` (`event_id`, `post_id`, `author_id`, `created_at`) via the `EventBus` abstraction.
- **FR-003**: Fanout module MUST consume `PostPublished`, check author celebrity status via `SocialGraphPort`, and apply hybrid fanout: push (`FanoutPostToUser`) for normal users, skip push for celebrities.
- **FR-004**: For normal users, Fanout MUST filter out muted, blocked, and restricted recipients using `UserQueryPort` before enqueueing `FanoutPostToUser`.
- **FR-005**: Fanout workers MUST consume `FanoutPostToUser` and append `{ post_id, created_at }` to each recipient's timeline via `FeedWritePort`, enforcing a configurable max timeline size.
- **FR-006**: Notification module MUST consume `PostPublished` asynchronously (fire-and-forget) and record notification dispatch.
- **FR-007**: All cross-module communication MUST use explicit ports (`PostCommandPort`, `SocialGraphPort`, `UserQueryPort`, `FeedWritePort`) and domain events with ID-only references, with zero cross-module DB joins.

## Clarifications

### Session 2026-12-20

- Q: What follower-count threshold should mark an author as a celebrity (skipping push fanout)? → A: Configurable property (default `10,000`; also supports `5,000` or other configured values).
- Q: What default maximum timeline size per user should `FeedWritePort` enforce? → A: Configurable property with default `1,000` entries per user.
- Q: What default per-user rate limit should `POST /v1/me/feed` enforce at the API edge? → A: Configurable property with default `10` posts per minute per user.

### Key Entities *(include if feature involves data)*

- **Post**: `id`, `author_id`, `content`, `media_urls`, `created_at` (Post module).
- **TimelineEntry**: `owner_id`, `post_id`, `created_at` (Feed module).
- **PostPublished**: `event_id`, `post_id`, `author_id`, `created_at` (Domain Event).
- **FanoutPostToUser**: `post_id`, `recipient_id`, `created_at` (Fanout Queue Message).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: `POST /v1/me/feed` returns `201 Created` without waiting for fanout or notification completion.
- **SC-002**: 100% of muted/blocked/restricted recipients are excluded from `FanoutPostToUser` delivery.
- **SC-003**: Celebrity authors produce zero `FanoutPostToUser` messages on publish.
- **SC-004**: Recipient timelines never exceed the configured maximum size.

## Assumptions

- Built as a Spring Boot / Spring Modulith modular monolith using the OpenAPI-generated models in `com.example.newsfeed.contracts.model`.
- Initial `EventBus`, `MessageQueue`, and `CacheClient` adapters run in-process behind replaceable interfaces.
- Per project constitution `v2.0.0`, no automated tests will be written.
