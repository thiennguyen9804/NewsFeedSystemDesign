---

description: "Task list for Feed Retrieval Flow (Read & Hydration)"
---

# Tasks: Feed Retrieval Flow (Read & Hydration)

**Input**: Design documents from `/specs/003-feed-retrieval-hydration/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `quickstart.md`

**Tests**: None (prohibited by project constitution v2.0.0).

## Phase 1: Foundational Port Extensions

- [x] T001 [P] Add `UserEntity`, `UserRepository`, and `UserQueryPort.findAuthorSummaries(List<String>)` in `src/main/java/com/example/newsfeedsystemdesign/modules/identity/`
- [x] T002 [P] Add `SocialGraphPort.getFollowedCelebrityIds(String userId)` in `src/main/java/com/example/newsfeedsystemdesign/modules/socialgraph/`
- [x] T003 [P] Add `PostQueryPort` (`findPostsByIds`, `findRecentPostsByAuthors`) and `PostRepository` query methods in `src/main/java/com/example/newsfeedsystemdesign/modules/post/`

## Phase 2: User Story 1 & 2 - Feed Retrieval, Celebrity Merge & Hydration (Priority: P1/P2)

- [x] T004 Implement `FeedQueryPort` (`@NamedInterface`) and `FeedQueryService` (merge timeline + celebrity posts, filter via `UserQueryPort`, ISO-8601 cursor pagination, batch-hydrate `HydratedFeedItem`) in `src/main/java/com/example/newsfeedsystemdesign/modules/feed/FeedQueryPort.java`
- [x] T005 Add `GET /v1/me/feed` (`cursor`, `limit` params) to `FeedController` in `src/main/java/com/example/newsfeedsystemdesign/edge/FeedController.java`

## Phase 3: Polish

- [x] T006 Verify code compiles/structure matches OpenAPI models (`FeedPageResponse`, `HydratedFeedItem`, `AuthorSummary`, `FeedActions`, `FeedCounters`)
