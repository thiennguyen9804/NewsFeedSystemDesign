# Feature Specification: Feed Retrieval Flow (Read & Hydration)

**Feature Branch**: `003-feed-retrieval-hydration`

**Created**: 2026-12-20

**Status**: Draft

**Input**: User description: "### Feed Retrieval Flow (Read & Hydration)"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Retrieve Paginated Reverse-Chronological Feed (Priority: P1)

As an authenticated user, I want to fetch my news feed via `GET /v1/me/feed?cursor=<optional>&limit=<optional>` so that I see recent posts from followed authors in reverse-chronological order with cursor-based pagination.

**Why this priority**: Feed retrieval is the primary read path of the News Feed system.

**Independent Test**: Call `GET /v1/me/feed?limit=20` with a valid `auth_token` and verify `200 OK` returning `FeedPageResponse` (`items` ordered newest-first and `next_cursor` or `null`).

**Acceptance Scenarios**:

1. **Given** an authenticated user with timeline entries, **When** `GET /v1/me/feed` is called, **Then** the Edge authenticates the token, calls `FeedQueryPort.getHydratedFeed(userId, cursor, limit)`, and returns `200 OK` with `FeedPageResponse`.
2. **Given** an unauthenticated request, **When** `GET /v1/me/feed` is called, **Then** the Edge rejects with `401` `ErrorResponse`.

---

### User Story 2 - Read-Time Celebrity Merge & Batched Hydration (Priority: P2)

As a follower of both normal and high-follower (celebrity) authors, I want my feed to merge pre-computed timeline entries with recent celebrity posts at read time, and batch-hydrate post content, author profiles, and interaction counters/actions.

**Why this priority**: Hybrid pull-on-read for celebrities avoids write-fanout hotkeys while batched hydration prevents N+1 lookups.

**Independent Test**: Follow a celebrity author and a normal author, call `GET /v1/me/feed`, and verify posts from both appear in reverse-chronological order with hydrated `AuthorSummary`, `FeedActions`, and `FeedCounters`.

**Acceptance Scenarios**:

1. **Given** a user following celebrity authors, **When** `FeedQueryPort.getHydratedFeed` runs, **Then** it fetches timeline `post_id`s, queries `SocialGraphPort` + `PostQueryPort` for recent celebrity posts, merges and sorts reverse-chronologically, and applies cursor/limit.
2. **Given** the merged `post_id` page, **When** hydrating items, **Then** the Feed module batch-fetches posts via `PostQueryPort` and author profiles via `UserQueryPort`, honoring mute/block/visibility filters.

### Edge Cases

- What happens when `cursor` is omitted? Start from the most recent item.
- What happens when no more items exist? Return `next_cursor: null`.
- What happens when a timeline `post_id` points to a deleted or invisible post? Skip it gracefully without failing the page.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Edge layer MUST authenticate `auth_token` on `GET /v1/me/feed` and delegate to `FeedQueryPort.getHydratedFeed(userId, cursor, limit)`.
- **FR-002**: `FeedQueryPort` MUST retrieve timeline entries for `userId` in reverse-chronological order.
- **FR-003**: `FeedQueryPort` MUST merge recent posts from followed celebrity authors (via `SocialGraphPort` + `PostQueryPort`) at read time.
- **FR-004**: `FeedQueryPort` MUST batch-hydrate `HydratedFeedItem`s (`post_id`, `author`, `content`, `media_urls`, `created_at`, `actions`, `counters`) via `PostQueryPort` and `UserQueryPort`, excluding muted/blocked/restricted authors.
- **FR-005**: `FeedQueryPort` MUST return `FeedPageResponse` with `items` and nullable `next_cursor`.

## Clarifications

### Session 2026-12-20

- Q: How should the pagination cursor (`cursor` / `next_cursor`) be represented? → A: ISO-8601 timestamp of the last returned item.
- Q: How should `HydratedFeedItem.actions` and `counters` be populated before a likes/replies module exists? → A: Default to `false` (`liked`, `replied`) and `0` (`likes`, `replies`).

### Key Entities *(include if feature involves data)*

- **TimelineEntry**: `owner_id`, `post_id`, `created_at` (Feed module).
- **HydratedFeedItem**: `post_id`, `author` (`AuthorSummary`), `content`, `media_urls`, `created_at`, `actions`, `counters` (OpenAPI model).
- **FeedPageResponse**: `items`, `next_cursor` (OpenAPI model).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: `GET /v1/me/feed` returns items strictly ordered by `created_at` descending.
- **SC-002**: Celebrity posts appear in followers' feeds without any push-fanout writes.
- **SC-003**: Hydration uses batched lookups rather than per-item N+1 queries.

## Assumptions

- Uses OpenAPI-generated `FeedPageResponse`, `HydratedFeedItem`, `AuthorSummary`, `FeedActions`, `FeedCounters` in `com.example.newsfeed.contracts.model`.
- Per project constitution `v2.0.0`, no automated tests will be written.
