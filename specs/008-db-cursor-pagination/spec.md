# Feature Specification: Database-Level Cursor & Limit Pagination in FeedQueryPort

**Feature Branch**: `008-db-cursor-pagination`

**Created**: 2026-12-24

**Status**: Draft

**Input**: User description: "@src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryPort.java currently load a whole data in database and then cutoff, I want it to query by cursor and limit"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Push-Down Cursor & Limit Queries for Timeline & Celebrity Posts (Priority: P1)

As a backend engineer, I want `FeedQueryPort.getHydratedFeed` to push `cursor` (`createdAt < cursorTime`) and `limit` (`PageRequest.of(0, pageSize + 1)`) down to `TimelineEntryRepository` and `PostQueryPort` so that only the needed page of records is fetched from the database.

**Why this priority**: Loading all timeline rows into memory violates bounded-workload guarantees and degrades as timelines grow.

**Independent Test**: Verify `TimelineEntryRepository` and `PostRepository` accept `cursorTime` and `Pageable` (`limit + 1`) and `FeedQueryServiceTest` passes.

**Acceptance Scenarios**:

1. **Given** a `cursor` timestamp and `limit`, **When** `FeedQueryPort.getHydratedFeed` runs, **Then** `TimelineEntryRepository` queries only entries with `ownerId = userId` and `createdAt < cursorTime` ordered descending, limited to `pageSize + 1` (or `pageSize + 1` from top when `cursor` is null).
2. **Given** followed celebrity authors, **When** `FeedQueryPort.getHydratedFeed` fetches recent celebrity posts, **Then** `PostQueryPort.findRecentPostsByAuthors` also filters by `createdAt < cursorTime` (when `cursor` is present) and `Pageable` (`pageSize + 1`).

### Edge Cases

- What happens when `cursor` is null/blank? Query without the `createdAt < cursorTime` predicate, still bounded by `Pageable`.
- What happens when `hasMore` is checked? Fetching `pageSize + 1` rows lets `FeedQueryService` detect `hasMore` without a separate `COUNT(*)` query.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `TimelineEntryRepository` MUST provide cursor+limit query methods (`findByOwnerIdOrderByCreatedAtDesc(ownerId, pageable)` and `findByOwnerIdAndCreatedAtLessThanOrderByCreatedAtDesc(ownerId, cursor, pageable)`).
- **FR-002**: `PostRepository` and `PostQueryPort.findRecentPostsByAuthors` MUST support optional `cursorTime` (`createdAt < cursorTime`) and `Pageable` (`pageSize + 1`).
- **FR-003**: `FeedQueryService` MUST pass `cursorTime` and `pageSize + 1` to both repositories/ports instead of loading all rows.

### Key Entities *(include if feature involves data)*

- **TimelineEntryRepository**, **PostRepository**, **PostQueryPort**, **FeedQueryPort**.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Neither `TimelineEntryRepository` nor `PostRepository` loads unbounded rows during `getHydratedFeed`.
- **SC-002**: `FeedQueryServiceTest` passes with updated cursor/limit repository calls.

## Assumptions

- `FeedWriteService` still uses `findByOwnerIdOrderByCreatedAtDesc(ownerId)` (or `Pageable`) for trimming; `getHydratedFeed` uses the bounded `Pageable` methods.
