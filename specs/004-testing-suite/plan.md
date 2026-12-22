# Implementation Plan: Core Logic Unit, BDD (Cucumber), and k6 Load Testing Suite

**Branch**: `004-testing-suite` | **Date**: 2026-12-22 | **Spec**: [spec.md](file:///home/hayashing/IdeaProjects/NewsFeedSystemDesign/specs/004-testing-suite/spec.md)

**Input**: Feature specification from `/specs/004-testing-suite/spec.md`

## Summary

Add focused JUnit 5 + Mockito unit tests under `src/test/java/` covering 80% of core logic (`PostService`, `FanoutOrchestrator`, `FeedWriteService`, `FeedQueryService`, `SocialGraphService`, `UserQueryService`), a root-located Cucumber BDD suite under `cucumber/` (features + step definitions), and a root-located `k6` load test under `load-tests/feed-load.js`.

## Technical Context

**Language/Version**: Java 25, JUnit 5, Mockito, Cucumber 7.x, k6 (JavaScript)
**Primary Dependencies**: `spring-boot-starter-webmvc-test` (JUnit 5 + Mockito), `io.cucumber:cucumber-java`, `io.cucumber:cucumber-spring`, `io.cucumber:cucumber-junit-platform-engine`
**Storage**: H2 in-memory (for BDD Spring context); pure mocks for unit tests
**Testing**: JUnit 5 + Mockito (`src/test/`), Cucumber (`cucumber/`), k6 (`load-tests/`)
**Target Platform**: JVM / Linux server + k6 CLI
**Project Type**: Modular Monolith (Spring Modulith)
**Performance Goals**: `k6` `p(95) < 500ms`, `< 1%` unexpected error rate
**Constraints**: Per Constitution `v3.0.0`, unit tests live under `src/test/`, while `k6` and Cucumber BDD suites MUST live at repository root (`load-tests/`, `cucumber/`).
**Scale/Scope**: 6 core unit test classes, 1–2 Cucumber feature files + Spring steps, 1 k6 load test script

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I–IV**: PASS — Tests exercise public ports and edge endpoints without violating module boundaries.
- **V. Targeted Testing & Root-Located Suites**: PASS — Unit tests under `src/test/`; Cucumber under `cucumber/`; k6 under `load-tests/`.

## Project Structure

### Documentation (this feature)

```text
specs/004-testing-suite/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── tasks.md
```

### Source Code (repository root)

```text
src/test/java/com/example/newsfeedsystemdesign/
├── modules/post/PostServiceTest.java
├── modules/fanout/FanoutOrchestratorTest.java
├── modules/feed/FeedWriteServiceTest.java
├── modules/feed/FeedQueryServiceTest.java
├── modules/socialgraph/SocialGraphServiceTest.java
└── modules/identity/UserQueryServiceTest.java

cucumber/
├── features/feed.feature
└── java/com/example/newsfeedsystemdesign/bdd/
    ├── CucumberSpringConfig.java
    └── FeedStepDefinitions.java

load-tests/
└── feed-load.js
```

**Structure Decision**: Unit tests in `src/test/java/`; Cucumber BDD in root `cucumber/` (wired via `build-helper-maven-plugin` or `maven-surefire-plugin` test resources/sources); k6 in root `load-tests/`.

## Complexity Tracking

No constitution violations.
