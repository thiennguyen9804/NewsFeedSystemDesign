# Tasks: Cache-Backed Feed Timeline

**Input**: Design documents from `/specs/009-cache-feed-timeline/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Tests**: Include focused unit tests because the specification defines independent test scenarios for both write and read flows.

**Organization**: Tasks are grouped by user story so cache write and read behavior can be implemented and verified independently.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel when files differ and prerequisites are complete
- **[Story]**: Maps a task to a user story from spec.md
- Task descriptions name exact project-relative file paths

## Path Conventions

- Single Spring project: production files under `src/main/java/` and tests under `src/test/java/`.

## Phase 1: Setup

**Purpose**: Establish the focused test baseline before changing cache behavior

- [X] T001 Run baseline tests with `./mvnw test -Dtest=FeedWriteServiceTest,FeedQueryServiceTest` for `src/test/java/com/example/newsfeedsystemdesign/modules/feed/FeedWriteServiceTest.java` and `src/test/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryServiceTest.java`

---

## Phase 2: Foundational Cache Support

**Purpose**: Define a typed cache timeline value and atomic cache update primitive required by both stories

- [X] T002 [P] Add a same-key concurrent-update regression test in `src/test/java/com/example/newsfeedsystemdesign/shared/CacheClientTest.java`
- [X] T003 [P] Create `TimelineEntry` with fields and constraints from `data-model.md` (`TimelineEntry.postId`, `TimelineEntry.createdAt`) in `src/main/java/com/example/newsfeedsystemdesign/modules/feed/TimelineEntry.java`
- [X] T004 Create `CachedTimeline` with fields and constraints from `data-model.md` (`CachedTimeline.ownerId`, `CachedTimeline.entries`) in `src/main/java/com/example/newsfeedsystemdesign/modules/feed/CachedTimeline.java`
- [X] T005 [P] Implement `CacheClient.update(String key, Class<T> type, Supplier<T> initialValue, UnaryOperator<T> mutation)` and atomic in-memory behavior in `src/main/java/com/example/newsfeedsystemdesign/shared/CacheClient.java`

**Checkpoint**: Feed module can represent an owner timeline as a typed cache value and update a cache key atomically.

---

## Phase 3: User Story 1 - Write Timeline Entries to Cache (Priority: P1)

**Goal**: Fanout appends and trims each owner's timeline in cache without timeline database writes.

**Independent Test**: `FeedWriteServiceTest` verifies append, newest-first ordering, configured maximum size, and cache failure propagation.

### Tests for User Story 1

- [X] T006 [P] [US1] Update `src/test/java/com/example/newsfeedsystemdesign/modules/feed/FeedWriteServiceTest.java` to cover cache append, max-size trimming, same-timestamp ordering, and surfaced cache errors

### Implementation for User Story 1

- [X] T007 [US1] Update `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedWritePort.java` to atomically append and trim the owner's `CachedTimeline` through `CacheClient`, without timeline repository reads or writes

**Checkpoint**: A successful append is readable from cache, and the owner's cached timeline stays within its configured maximum.

---

## Phase 4: User Story 2 - Read Timeline Entries from Cache (Priority: P1)

**Goal**: Feed retrieval reads cached timeline references with cursor and page bounds, without database fallback.

**Independent Test**: `FeedQueryServiceTest` verifies first-page and cursor reads, bounded selection, empty result on cache miss, and surfaced cache errors; existing hydration and visibility behavior remains intact.

### Tests for User Story 2

- [X] T008 [P] [US2] Update `src/test/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryServiceTest.java` to cover cached first-page and cursor reads, cache miss, page-size-plus-one behavior, and surfaced cache errors

### Implementation for User Story 2

- [X] T009 [US2] Update `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryPort.java` to read `CachedTimeline` from `CacheClient`, apply cursor and bounded page selection, and preserve post hydration, visibility filtering, celebrity retrieval, and response cursors

**Checkpoint**: Feed pages use cache for timeline entries and retain existing response semantics.

---

## Phase 5: Polish & Cross-Cutting Validation

**Purpose**: Verify both stories together and check no timeline database path remains in either port

- [X] T010 Run focused validation `./mvnw test -Dtest=FeedWriteServiceTest,FeedQueryServiceTest` as documented in `specs/009-cache-feed-timeline/quickstart.md`
- [X] T011 Review `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedWritePort.java` and `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryPort.java` to confirm both use cache for timeline data and no timeline JPA entity or repository remains
- [X] T012 Run the full suite with `./mvnw test` to verify existing root-located Cucumber tests and unrelated feed behavior remain intact
- [X] T013 Remove `TimelineEntryEntity.java` and `TimelineEntryRepository.java` from `src/main/java/com/example/newsfeedsystemdesign/modules/feed/`, drop the legacy table from `src/main/resources/data.sql` and `src/main/resources/data-sqlite.sql`, and verify absence in `src/test/java/com/example/newsfeedsystemdesign/NewsFeedSystemDesignApplicationTests.java`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup; blocks both user stories
- **User Story 1 (Phase 3)**: Depends on Foundational
- **User Story 2 (Phase 4)**: Depends on Foundational; can be implemented independently from User Story 1 using seeded cache values
- **Polish (Phase 5)**: Depends on both user stories

### User Story Dependencies

- **User Story 1 (P1)**: Starts after Phase 2; no dependency on User Story 2
- **User Story 2 (P1)**: Starts after Phase 2; independently testable with a seeded cached timeline

### Within Each Story

- Write and run regression tests before changing the corresponding port
- Complete cache value and atomic update foundation before either story
- Preserve existing cross-module post hydration and visibility checks
- Run focused tests before full-suite validation

## Parallel Opportunities

- `T002` and `T003` touch different files and can proceed in parallel.
- After `T002` and `T003`, `T004` and `T005` can proceed in parallel.
- After Phase 2, `T006` and `T008` can be prepared in parallel because they modify separate test files.
- `T007` and `T009` modify separate port files and can proceed in parallel after the corresponding tests are in place.

## Parallel Example: User Stories

```text
Task: "Update FeedWriteServiceTest for cache append and trimming"
Task: "Update FeedQueryServiceTest for cached cursor reads and cache misses"
```

## Implementation Strategy

### MVP First

Implement both P1 stories after the shared cache foundation. The feature is complete only when timeline writes and reads both use cache.

1. Run focused baseline tests.
2. Add typed cached timeline data and atomic cache updates.
3. Implement User Story 1, then validate independently.
4. Implement User Story 2, then validate independently.
5. Run focused and full test suites.

### Incremental Delivery

1. Deliver bounded, atomic cache-backed writes.
2. Deliver cache-backed cursor reads with no database fallback.
3. Verify existing feed hydration, privacy filtering, celebrity retrieval, and Cucumber behavior.

## Notes

- `[P]` marks work on separate files with no unmet dependency.
- `data-model.md` is canonical for timeline value fields and constraints; implementing model tasks cite each field explicitly.
- The current cache is in-memory and volatile; restart/backfill behavior remains as documented in `research.md`.
