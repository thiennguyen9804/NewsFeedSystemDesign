---

description: "Task list for Feed Publishing & Fanout Flow"
---

# Tasks: Feed Publishing & Fanout Flow

**Input**: Design documents from `/specs/002-feed-publishing-fanout/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `quickstart.md`

**Tests**: None (prohibited by project constitution v2.0.0).

## Phase 1: Setup (Shared Infrastructure)

- [x] T001 Configure `@ConfigurationProperties` (`newsfeed.fanout.celebrity-threshold`, `newsfeed.feed.max-timeline-size`, `newsfeed.edge.rate-limit-per-minute`) in `src/main/resources/application.properties` and `src/main/java/com/example/newsfeed/shared/NewsFeedProperties.java`
- [x] T002 [P] Create `EventBus`, `MessageQueue`, `CacheClient`, `Clock`, and `IdGenerator` interfaces + in-memory adapters in `src/main/java/com/example/newsfeed/shared/`

---

## Phase 2: Foundational (Blocking Prerequisites)

- [x] T003 [P] Implement `identity` module (`UserEntity`, `UserSettingsEntity`, repositories, `UserQueryPort`, `UserQueryService`) in `src/main/java/com/example/newsfeed/modules/identity/`
- [x] T004 [P] Implement `socialgraph` module (`RelationshipEntity`, repository, `SocialGraphPort`, `SocialGraphService` with configurable celebrity threshold) in `src/main/java/com/example/newsfeed/modules/socialgraph/`

**Checkpoint**: Foundation ready — user story implementation can begin.

---

## Phase 3: User Story 1 - Publish Post at API Edge & Persist in Post Module (Priority: P1) 🎯 MVP

**Goal**: Authenticate, rate-limit, persist/cache `Post`, emit `PostPublished`, return `201 Created`.

- [x] T005 [US1] Implement `post` module (`PostEntity`, `PostRepository`, `PostCommandPort`, `PostService` persisting + caching + emitting `PostPublished`) in `src/main/java/com/example/newsfeed/modules/post/`
- [x] T006 [US1] Implement `edge` layer (`RateLimiter`, `FeedController` for `POST /v1/me/feed`, `EdgeExceptionHandler` returning `ErrorResponse`, security config) in `src/main/java/com/example/newsfeed/edge/`

**Checkpoint**: User Story 1 (MVP) complete.

---

## Phase 4: User Story 2 - Hybrid Fanout Orchestration & Timeline Delivery (Priority: P2)

**Goal**: Consume `PostPublished`, apply hybrid push/pull, filter muted/blocked/restricted recipients, enqueue `FanoutPostToUser`, and append to capped timeline via `FeedWritePort`.

- [x] T007 [US2] Implement `feed` module (`TimelineEntryEntity`, `TimelineEntryRepository`, `FeedWritePort`, `FeedWriteService` enforcing `maxTimelineSize` trim) in `src/main/java/com/example/newsfeed/modules/feed/`
- [x] T008 [US2] Implement `fanout` module (`FanoutOrchestrator` consuming `PostPublished` + checking `SocialGraphPort.isCelebrity` + filtering via `UserQueryPort` + enqueueing `FanoutPostToUser`, and `FanoutWorker` writing to `FeedWritePort`) in `src/main/java/com/example/newsfeed/modules/fanout/`

**Checkpoint**: User Stories 1 and 2 complete.

---

## Phase 5: User Story 3 - Async Post Notification Dispatch (Priority: P3)

**Goal**: Consume `PostPublished` asynchronously and log notification dispatch.

- [x] T009 [US3] Implement `notification` module (`NotificationLogEntity`, `NotificationLogRepository`, `NotificationListener` consuming `PostPublished` asynchronously) in `src/main/java/com/example/newsfeed/modules/notification/`

**Checkpoint**: All user stories complete.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [x] T010 Verify full build and OpenAPI model integration with `./mvnw clean compile`
