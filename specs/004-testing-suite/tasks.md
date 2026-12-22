---

description: "Task list for Core Logic Unit, BDD (Cucumber), and k6 Load Testing Suite"
---

# Tasks: Core Logic Unit, BDD (Cucumber), and k6 Load Testing Suite

**Input**: Design documents from `/specs/004-testing-suite/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `quickstart.md`

## Phase 1: Setup (Maven & Root Suite Wiring)

- [x] T001 Add Cucumber 7.x (`cucumber-java`, `cucumber-spring`, `cucumber-junit-platform-engine`, `junit-platform-suite`) dependencies and `build-helper-maven-plugin` (for root `cucumber/java` and `cucumber/features`) to `pom.xml`

## Phase 2: User Story 1 - Core Logic Unit Tests (Priority: P1) 🎯 MVP

- [x] T002 [P] [US1] Create `PostServiceTest.java` (valid publish + blank content rejection) and `UserQueryServiceTest.java` (mute/block/private filtering + batch summaries) in `src/test/java/com/example/newsfeedsystemdesign/modules/`
- [x] T003 [P] [US1] Create `SocialGraphServiceTest.java` (celebrity threshold) and `FanoutOrchestratorTest.java` (hybrid push/pull + eligible filtering) in `src/test/java/com/example/newsfeedsystemdesign/modules/`
- [x] T004 [P] [US1] Create `FeedWriteServiceTest.java` (max timeline size trim) and `FeedQueryServiceTest.java` (celebrity merge, cursor pagination, mute/block filter, hydration) in `src/test/java/com/example/newsfeedsystemdesign/modules/feed/`

## Phase 3: User Story 2 - Root-Located Cucumber BDD Suite (Priority: P2)

- [x] T005 [US2] Create `cucumber/features/feed.feature` covering `POST /v1/me/feed`, `GET /v1/me/feed`, auth `401`, and rate limit `429`
- [x] T006 [US2] Create `cucumber/java/com/example/newsfeedsystemdesign/bdd/CucumberSpringConfig.java`, `RunCucumberTest.java`, and `FeedStepDefinitions.java`

## Phase 4: User Story 3 - Root-Located k6 Load Test (Priority: P3)

- [x] T007 [P] [US3] Create `load-tests/feed-load.js` exercising `POST /v1/me/feed` and `GET /v1/me/feed` with `p(95)<500` and `rate<0.01` thresholds

## Phase 5: Polish

- [x] T008 Verify unit + Cucumber + k6 files match `specs/004-testing-suite/quickstart.md`
