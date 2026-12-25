# Feature Specification: Cache-Backed Feed Timeline

**Feature Branch**: `009-cache-feed-timeline`

**Created**: 2026-12-25

**Status**: Draft

**Input**: User description: "`FeedQueryPort` and `FeedWritePort` should read and write timeline data in cache, not in the database."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Write Timeline Entries to Cache (Priority: P1)

As the feed system, I want new timeline entries stored in cache so that fanout writes do not depend on database timeline storage.

**Why this priority**: Timeline writes must use the requested storage before cache-backed reads can return newly fanned-out posts.

**Independent Test**: Append timeline entries for an owner and verify cache holds them in reverse-chronological order, within the configured timeline size, without writing timeline entries to the database.

**Acceptance Scenarios**:

1. **Given** an owner with no cached timeline, **When** a timeline entry is appended, **Then** the entry becomes available in that owner's cached timeline.
2. **Given** a cached timeline at its configured size, **When** a newer entry is appended, **Then** the timeline remains ordered newest-first and does not exceed its configured size.

---

### User Story 2 - Read Timeline Entries from Cache (Priority: P1)

As a feed reader, I want timeline entries retrieved from cache with cursor and page limit applied so that feed reads do not depend on database timeline storage.

**Why this priority**: Cache-backed reads complete the timeline storage change and keep feed retrieval bounded.

**Independent Test**: Seed an owner's cached timeline, request the first and next pages, and verify entries are returned in reverse-chronological order with the cursor and limit honored, without reading timeline entries from the database.

**Acceptance Scenarios**:

1. **Given** an owner's cached timeline, **When** the first feed page is requested, **Then** the response contains no more than the requested page size and is ordered newest-first.
2. **Given** a valid cursor and cached timeline entries older than it, **When** the next page is requested, **Then** only entries older than the cursor are eligible.
3. **Given** no cached timeline for an owner, **When** the feed is requested, **Then** the timeline portion is empty and the system does not fall back to database timeline reads.

### Edge Cases

- A missing cached timeline is treated as an empty timeline; no database fallback occurs.
- A blank cursor is treated as no cursor; a valid cursor excludes entries at or newer than that timestamp.
- Cache read or write failures are surfaced and do not produce a success-shaped response or database fallback.
- Timeline trimming preserves the newest entries when multiple entries share timestamps.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Timeline writes MUST store new entries in cache and MUST NOT write timeline entries to the database.
- **FR-002**: Timeline reads MUST retrieve entries from cache and MUST NOT read timeline entries from the database.
- **FR-003**: Cached timeline entries MUST be ordered newest-first and MUST NOT exceed the configured per-owner timeline size.
- **FR-004**: Timeline reads MUST apply the optional cursor and requested page limit before returning timeline entries.
- **FR-005**: A missing cached timeline MUST be treated as empty without a database fallback.
- **FR-006**: Cache access failures MUST be surfaced to the caller; they MUST NOT be hidden by database fallback or empty-success responses.
- **FR-007**: Existing feed hydration, visibility filtering, celebrity-post retrieval, and response pagination behavior MUST remain unchanged except for the source of timeline entries.

### Key Entities

- **Timeline entry**: An owner's reference to a post, ordered by creation time.
- **Cached timeline**: The bounded, ordered collection of timeline entries associated with one owner.
- **Feed page**: A page of hydrated posts assembled from timeline entries and existing feed sources.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Every successful timeline append is visible in the owner's subsequent cache-backed timeline read.
- **SC-002**: Timeline pages contain no more than the requested page size and contain no entries at or newer than a supplied cursor.
- **SC-003**: After any append, each owner's cached timeline contains no more than its configured maximum number of entries.
- **SC-004**: Missing cached timelines and cache failures never cause database timeline fallback.

## Assumptions

- The existing cache abstraction is the storage boundary for owner timelines; this feature does not select or introduce a cache product.
- A cache miss represents an empty timeline, not a request to restore entries from the database.
- Post content hydration and celebrity-post retrieval remain on their existing paths; this feature changes only timeline-entry reads and writes.
- The configured timeline size remains the retention limit for each owner's timeline.
