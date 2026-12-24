# Tasks: Database-Level Cursor & Limit Pagination

**Input**: Design documents from `/specs/008-db-cursor-pagination/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), data-model.md, research.md, quickstart.md

**Tests**: The feature specification requests verification through `FeedQueryServiceTest`, so focused unit-test updates are included.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- This is a single Java/Spring project: source is under `src/main/java/` and tests are under `src/test/java/`.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Establish the baseline before changing query behavior

- [X] T001 Run the existing `FeedQueryServiceTest` baseline with `./mvnw test -Dtest=FeedQueryServiceTest`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Add the bounded repository and port contracts required before feed orchestration can change

**CRITICAL**: No user story implementation can begin until these query contracts are available

- [X] T002 [P] Add bounded timeline repository methods for first-page and cursor pagination in `src/main/java/com/example/newsfeedsystemdesign/modules/feed/TimelineEntryRepository.java`
- [X] T003 [P] Add the cursor-aware, pageable celebrity post query method in `src/main/java/com/example/newsfeedsystemdesign/modules/post/PostRepository.java`
- [X] T004 [P] Extend `PostQueryPort.findRecentPostsByAuthors` with optional cursor and `Pageable` support and implement it in `src/main/java/com/example/newsfeedsystemdesign/modules/post/PostQueryPort.java`

**Checkpoint**: Repository and post-port pagination contracts are ready

---

## Phase 3: User Story 1 - Push-Down Cursor & Limit Queries (Priority: P1) - MVP

**Goal**: Have `FeedQueryService` fetch only bounded timeline and celebrity records at the database level, while preserving merged, filtered feed pagination.

**Independent Test**: `FeedQueryServiceTest` verifies that timeline and celebrity repository calls receive the cursor and `pageSize + 1` pageable, and that the returned page and next cursor remain correct.

### Tests for User Story 1

> **NOTE: Write these tests first and ensure they fail before implementation**

- [X] T005 [P] [US1] Update `src/test/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryServiceTest.java` to stub a bounded first-page timeline call with `PageRequest.of(0, 3)` and bounded celebrity-post call with no cursor
- [X] T006 [P] [US1] Add cursor-aware assertions to `src/test/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryServiceTest.java` for `findByOwnerIdAndCreatedAtLessThanOrderByCreatedAtDesc` and `PostQueryPort.findRecentPostsByAuthors`
- [X] T007 [US1] Add `hasMore`/`nextCursor` coverage to `src/test/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryServiceTest.java` by returning `pageSize + 1` eligible posts

### Implementation for User Story 1

- [X] T008 [P] [US1] Implement bounded timeline selection in `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryPort.java` by choosing the cursor or first-page repository method and passing `PageRequest.of(0, pageSize + 1)`
- [X] T009 [P] [US1] Pass optional cursor time and `PageRequest.of(0, pageSize + 1)` from `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryPort.java` to `PostQueryPort.findRecentPostsByAuthors`
- [X] T010 [US1] Preserve bounded merge, visibility filtering, descending sort, `hasMore`, and next-cursor behavior in `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryPort.java`
- [X] T011 [US1] Run `./mvnw test -Dtest=FeedQueryServiceTest` and resolve failures in `src/test/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryServiceTest.java`

**Checkpoint**: User Story 1 is fully functional and independently testable with database-level cursor and limit pagination

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Final validation and cleanup after the pagination path is complete

- [X] T012 [P] Run the quickstart validation `./mvnw test -Dtest=FeedQueryServiceTest`
- [X] T013 Remove obsolete in-service unbounded query assumptions and verify no imports or method calls remain in `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryPort.java`
- [X] T014 Review the final diff for bounded repository calls, cursor filtering, and `pageSize + 1` `hasMore` behavior across `src/main/java/com/example/newsfeedsystemdesign/modules/feed/`, `src/main/java/com/example/newsfeedsystemdesign/modules/post/`, and `src/test/java/com/example/newsfeedsystemdesign/modules/feed/`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion - blocks all user story work
- **User Story 1 (Phase 3)**: Depends on Foundational phase completion
- **Polish (Phase N)**: Depends on User Story 1 completion

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Phase 2 and has no dependencies on any other user story

### Within the User Story

- Update tests before implementation
- Repository and port contracts before feed orchestration
- Core implementation before integration validation
- Story complete before moving to polish

---

## Parallel Opportunities

- `T002` and `T003` can run in parallel because they modify separate repository interfaces
- `T004` depends on the post repository contract but can be developed alongside repository edits
- `T005` and `T006` can be written in parallel within the same test file only if edits are batched carefully
- `T008` and `T009` are parallelizable by implementation unit, but both land in `FeedQueryPort.java`, so the final edit should be applied coherently
- `T012` and `T014` can be performed together after implementation

## Parallel Example: User Story 1

```text
Task: "Update FeedQueryServiceTest for bounded first-page calls"
Task: "Add cursor-aware assertions to FeedQueryServiceTest"
Task: "Implement bounded timeline selection in FeedQueryPort"
Task: "Pass cursor and pageable to PostQueryPort"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational repository and port contracts
3. Complete Phase 3: User Story 1
4. **STOP and VALIDATE**: Run `./mvnw test -Dtest=FeedQueryServiceTest`
5. Complete only the polish tasks needed to confirm bounded behavior

### Incremental Delivery

1. Complete Setup and Foundational phases
2. Add User Story 1 with updated unit coverage
3. Run the targeted test and inspect the diff

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps tasks to the user story
- Each user story is independently completable and testable
- Commit after each task or logical task group
