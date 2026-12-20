# Feature Specification: NewsFeed OpenAPI Entities

**Feature Branch**: `001-newsfeed-openapi-entities`

**Created**: 2026-12-20

**Status**: Draft

**Input**: User description: "I want necessary entity for the system using OpenAPI Spec, based on architecture file"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Define Core Feed & Post OpenAPI Entities (Priority: P1)

As an API consumer or module integrator, I need standardized OpenAPI entity schemas for creating posts and retrieving hydrated news feeds so that edge endpoints (`POST /v1/me/feed` and `GET /v1/me/feed`) have clear, contract-first request and response payloads.

**Why this priority**: Publishing and retrieving feeds are the two primary flows of the News Feed system; without these core schemas, no client or module integration can proceed.

**Independent Test**: Validate the OpenAPI schema definitions for `CreatePostRequest`, `CreatePostResponse`, `Post`, `HydratedFeedItem`, and `FeedPageResponse` against an OpenAPI 3.x validator and verify all fields match `docs/ARCHITECTURE.md`.

**Acceptance Scenarios**:

1. **Given** an authenticated user submitting a post, **When** `POST /v1/me/feed` is called, **Then** the request body conforms to `CreatePostRequest` (`content`, optional `media_urls`) and the `201 Created` response conforms to `CreatePostResponse` (`post_id`, `created_at`).
2. **Given** an authenticated user fetching their feed, **When** `GET /v1/me/feed` is called with optional `cursor` and `limit`, **Then** the `200 OK` response conforms to `FeedPageResponse` containing `items` (`HydratedFeedItem[]`) and `next_cursor` (`string | null`).

---

### User Story 2 - Define Supporting Bounded-Context & Event Entities (Priority: P2)

As a system architect, I need OpenAPI/JSON-schema-compatible entity definitions for supporting bounded contexts (Identity, Social Graph, Fanout, Feed Timeline) and domain events (`PostPublished`, `FanoutPostToUser`) so that module boundaries remain explicit and ID-only cross-context references are enforced.

**Why this priority**: Supporting entities and domain events enable the modular monolith's asynchronous fanout and read-time hydration without leaking internal ORM models across modules.

**Independent Test**: Inspect the OpenAPI `components/schemas` section to confirm each bounded context's public entities (`UserProfile`, `UserSettings`, `Relationship`, `TimelineEntry`, `PostPublishedEvent`, `FanoutPostToUserEvent`) use identifier-only cross-module references.

**Acceptance Scenarios**:

1. **Given** a post is published, **When** the `PostPublished` domain event is emitted, **Then** its payload includes `event_id`, `post_id`, `author_id`, and `created_at` without embedding full `UserProfile` or `Post` entities.
2. **Given** fanout enqueues delivery for a follower, **When** `FanoutPostToUser` is produced, **Then** its payload includes `post_id`, `recipient_id`, and `created_at` using ID-only references.

---

### User Story 3 - Define Standard Error & Pagination Contracts (Priority: P3)

As an API consumer, I need consistent error and cursor-pagination schemas in the OpenAPI specification so that authentication failures, rate limits, and validation errors are handled uniformly at the API edge.

**Why this priority**: Edge enforcement (auth, rate limiting, input validation) requires predictable error responses across all endpoints.

**Independent Test**: Verify `ErrorResponse` and pagination query parameters (`cursor`, `limit`) are referenced consistently across all defined endpoints in the OpenAPI spec.

**Acceptance Scenarios**:

1. **Given** an unauthenticated or rate-limited request, **When** the API edge rejects it, **Then** the response conforms to `ErrorResponse` with a machine-readable `code` and human-readable `message`.

### Edge Cases

- What happens when `media_urls` is omitted or empty in `CreatePostRequest`? The schema MUST allow an empty array or omitted field, defaulting to `[]`.
- What happens when `next_cursor` is at the end of the feed? `next_cursor` MUST be nullable (`string | null`) and return `null` when no further items exist.
- What happens when `HydratedFeedItem` references a muted, blocked, or deleted author? Muted/blocked filtering occurs before exposure; deleted/unavailable author profiles MUST be handled gracefully without breaking feed hydration.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The OpenAPI specification MUST define `CreatePostRequest` (`content`: string, `media_urls`: string[]) and `CreatePostResponse` (`post_id`: string, `created_at`: date-time).
- **FR-002**: The OpenAPI specification MUST define `Post` (`id`, `author_id`, `content`, `media_urls`, `created_at`), `TimelineEntry` (`owner_id`, `post_id`, `created_at`), and `HydratedFeedItem` (`post_id`, `author` summary `{ id, username, avatar_url }`, `content`, `media_urls`, `created_at`, `actions` `{ liked, replied }`, `counters` `{ likes, replies }`).
- **FR-003**: The OpenAPI specification MUST define `FeedPageResponse` (`items`: `HydratedFeedItem[]`, `next_cursor`: nullable string) for reverse-chronological cursor pagination.
- **FR-004**: The OpenAPI specification MUST define supporting entities for Identity (`UserProfile`, `UserSettings` for mute/block/visibility), Social Graph (`Relationship` with celebrity/high-follower flag), and Domain Events (`PostPublished`, `FanoutPostToUser`) using ID-only cross-module references.
- **FR-005**: The OpenAPI specification MUST define `ErrorResponse` (`code`, `message`) for edge authentication, rate-limiting, and validation errors.
- **FR-006**: All schemas MUST be self-contained in a single OpenAPI 3.0.3 YAML specification at `contracts/openapi.yaml` (covering both HTTP edge schemas and internal/event schemas in `components/schemas`) so they can be referenced directly by modular monolith ports and API edge handlers.

## Clarifications

### Session 2026-12-20

- Q: Which OpenAPI specification version should be used? → A: OpenAPI 3.0.3 (widest tooling and codegen compatibility).
- Q: Where should the OpenAPI specification file be placed? → A: Single file at `contracts/openapi.yaml`.
- Q: Should internal bounded-context entities and domain events be included in the same OpenAPI `components/schemas`? → A: Yes, include both HTTP edge schemas and internal/event schemas in `components/schemas`.

### Key Entities *(include if feature involves data)*

- **Post**: Represents a user-created post (`id`, `author_id`, `content`, `media_urls`, `created_at`). Owned by Post module.
- **TimelineEntry**: Represents a feed index entry (`owner_id`, `post_id`, `created_at`). Owned by Feed module.
- **HydratedFeedItem**: Read-model projection combining `Post`, `AuthorSummary` (`id`, `username`, `avatar_url`), `FeedActions` (`liked`, `replied`), and `FeedCounters` (`likes`, `replies`).
- **UserProfile & UserSettings**: Represents user identity and mute/block/visibility preferences. Owned by Identity module.
- **Relationship**: Represents follower/friend edges and celebrity/high-follower status. Owned by Social Graph module.
- **PostPublished & FanoutPostToUser**: Asynchronous domain event payloads using ID-only references.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of core data types, domain events, and edge endpoints documented in `docs/ARCHITECTURE.md` are represented in the OpenAPI specification.
- **SC-002**: The OpenAPI specification passes structural validation with zero syntax or schema reference errors.
- **SC-003**: Zero cross-module embedded ORM/entity references exist; all cross-context links use string identifiers.

## Assumptions

- OpenAPI 3.0.3 YAML format at `contracts/openapi.yaml` will be used as the contract format.
- Authentication (`auth_token` Bearer header) is enforced at the API edge as a security scheme (`bearerAuth`), not inside domain entity payloads.
- Per project constitution v2.0.0, no automated tests will be written; verification is performed via OpenAPI schema validation and architectural review.
