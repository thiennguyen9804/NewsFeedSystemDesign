---

description: "Task list for Database-Level Cursor & Limit Pagination"
---

# Tasks: Database-Level Cursor & Limit Pagination

**Input**: Design documents from `/specs/008-db-cursor-pagination/`

- [x] T001 [P] Add `Pageable` + `createdAt < cursor` query methods to `TimelineEntryRepository.java`
- [x] T002 [P] Add `findByAuthorIdInAndCreatedAtLessThanOrderByCreatedAtDesc` to `PostRepository.java` and `findRecentPostsByAuthors(authorIds, cursor, limit)` to `PostQueryPort.java`
- [x] T003 Update `FeedQueryService` in `FeedQueryPort.java` to pass `cursorTime` and `PageRequest.of(0, pageSize + 1)`
- [x] T004 Update `FeedQueryServiceTest.java` to match cursor + `Pageable` repository/port signatures
