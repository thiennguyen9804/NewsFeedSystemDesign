# Research: Testing Suite

## Decisions

1. **Unit Tests (20% Effort / 80% Core Logic)**
   - Pure Mockito unit tests (no Spring context) for `PostService`, `FanoutOrchestrator`, `FeedWriteService`, `FeedQueryService`, `SocialGraphService`, `UserQueryService`. Fast execution (<1s).
2. **Root-Located Cucumber BDD (`cucumber/`)**
   - `cucumber/features/feed.feature` + `cucumber/java/...` step definitions.
   - `pom.xml` adds `cucumber-java`, `cucumber-spring`, `cucumber-junit-platform-engine`, and `junit-platform-suite` + `build-helper-maven-plugin` so `./mvnw test` discovers `cucumber/java` and `cucumber/features`.
3. **Root-Located k6 Load Test (`load-tests/feed-load.js`)**
   - Exercises `POST /v1/me/feed` and `GET /v1/me/feed` with per-VU Bearer tokens to avoid artificial `429` rate-limit collisions.
