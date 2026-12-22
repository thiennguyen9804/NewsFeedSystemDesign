# Data Model: Testing Suite

No new domain entities. Test artifacts:

- `src/test/java/.../*Test.java` — JUnit 5 + Mockito unit tests.
- `cucumber/features/feed.feature` — Gherkin scenarios for publish, fanout, and feed retrieval.
- `cucumber/java/.../FeedStepDefinitions.java` — Spring Boot TestRestTemplate / MockMvc steps.
- `load-tests/feed-load.js` — k6 script with `http_req_duration` `p(95)<500` and `http_req_failed` `rate<0.01` thresholds.
