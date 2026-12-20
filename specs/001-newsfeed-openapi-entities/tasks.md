---

description: "Task list for NewsFeed OpenAPI Entities"
---

# Tasks: NewsFeed OpenAPI Entities

**Input**: Design documents from `/specs/001-newsfeed-openapi-entities/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `quickstart.md`

**Tests**: None (prohibited by project constitution v2.0.0).

**Organization**: Tasks are grouped by user story to enable independent implementation and validation of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Initialize contract directory and OpenAPI 3.0.3 document skeleton

- [x] T001 Create `contracts/` directory at repository root and initialize `contracts/openapi.yaml` with OpenAPI `3.0.3` header, `info`, `servers`, and `components.securitySchemes.bearerAuth`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Define shared primitive/reusable components required by all stories

- [x] T002 Add `components/parameters` (`CursorParam`, `LimitParam`) and `components/schemas` base structure in `contracts/openapi.yaml`

**Checkpoint**: Foundation ready — user story schema and path definitions can now proceed

---

## Phase 3: User Story 1 - Define Core Feed & Post OpenAPI Entities (Priority: P1) 🎯 MVP

**Goal**: Define edge endpoints (`POST /v1/me/feed`, `GET /v1/me/feed`) and core Post/Feed schemas.

**Independent Test**: Validate `CreatePostRequest`, `CreatePostResponse`, `Post`, `HydratedFeedItem`, `FeedPageResponse`, and both `/v1/me/feed` paths in `contracts/openapi.yaml` against OpenAPI 3.0.3 schema rules.

### Implementation for User Story 1

- [x] T003 [US1] Define `Post`, `CreatePostRequest`, and `CreatePostResponse` schemas in `contracts/openapi.yaml` (citing `data-model.md`: `Post.author_id` ID-only reference)
- [x] T004 [US1] Define `AuthorSummary`, `FeedActions`, `FeedCounters`, `HydratedFeedItem`, and `FeedPageResponse` (`next_cursor` nullable string) in `contracts/openapi.yaml` (citing `data-model.md`: `FeedPageResponse.next_cursor`)
- [x] T005 [US1] Define `POST /v1/me/feed` (`201 Created`) and `GET /v1/me/feed` (`200 OK` with `CursorParam`, `LimitParam`) paths in `contracts/openapi.yaml`

**Checkpoint**: User Story 1 (MVP) complete and independently validatable.

---

## Phase 4: User Story 2 - Define Supporting Bounded-Context & Event Entities (Priority: P2)

**Goal**: Define Identity, Social Graph, Feed Timeline, and Domain Event schemas using ID-only cross-module references.

**Independent Test**: Inspect `contracts/openapi.yaml` `components/schemas` to confirm `UserProfile`, `UserSettings`, `Relationship`, `TimelineEntry`, `PostPublished`, and `FanoutPostToUser` use string IDs only.

### Implementation for User Story 2

- [x] T006 [US2] Define `UserProfile` (`avatar_url` nullable) and `UserSettings` (`muted_user_ids`, `blocked_user_ids`, `visibility`) in `contracts/openapi.yaml` (citing `data-model.md`: `UserSettings.user_id`)
- [x] T007 [US2] Define `Relationship` (`follower_id`, `followee_id`, `is_celebrity`, `created_at`) and `TimelineEntry` (`owner_id`, `post_id`, `created_at`) in `contracts/openapi.yaml` (citing `data-model.md`: `Relationship.follower_id`, `TimelineEntry.post_id`)
- [x] T008 [US2] Define domain event schemas `PostPublished` (`event_id`, `post_id`, `author_id`, `created_at`) and `FanoutPostToUser` (`post_id`, `recipient_id`, `created_at`) in `contracts/openapi.yaml` (citing `data-model.md`: `PostPublished.author_id`, `FanoutPostToUser.recipient_id`)

**Checkpoint**: User Stories 1 and 2 complete.

---

## Phase 5: User Story 3 - Define Standard Error & Pagination Contracts (Priority: P3)

**Goal**: Define `ErrorResponse` and wire `400`, `401`, and `429` error responses to edge endpoints.

**Independent Test**: Verify `ErrorResponse` is referenced by `POST /v1/me/feed` and `GET /v1/me/feed` in `contracts/openapi.yaml`.

### Implementation for User Story 3

- [x] T009 [US3] Define `ErrorResponse` (`code`, `message`) in `contracts/openapi.yaml` (citing `data-model.md`: `ErrorResponse`)
- [x] T010 [US3] Attach `400`, `401`, and `429` responses referencing `ErrorResponse` to `POST /v1/me/feed` and `GET /v1/me/feed` in `contracts/openapi.yaml`

**Checkpoint**: All user stories complete.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Final structural validation

- [x] T011 Validate `contracts/openapi.yaml` YAML syntax and OpenAPI 3.0.3 structure per `specs/001-newsfeed-openapi-entities/quickstart.md`

---

## Dependencies & Execution Order

- **Phase 1 (Setup)** → **Phase 2 (Foundational)** → **Phase 3 (US1)** → **Phase 4 (US2)** → **Phase 5 (US3)** → **Phase 6 (Polish)**
- All tasks edit `contracts/openapi.yaml`, so execute sequentially in task ID order.

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 (T001) + Phase 2 (T002)
2. Complete Phase 3 (T003–T005)
3. Validate `contracts/openapi.yaml` for core `/v1/me/feed` endpoints
4. Proceed to Phase 4 (US2), Phase 5 (US3), and Phase 6 (T011)
