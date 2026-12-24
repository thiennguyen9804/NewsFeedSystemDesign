---

description: "Task list for Real JWT Signature Validation & Perf Bypass Profile"
---

# Tasks: Real JWT Signature Validation & Perf Bypass Profile

**Input**: Design documents from `/specs/006-real-jwt-auth/`

- [x] T001 Add `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, `jjwt-jackson` (`0.12.6`) to `pom.xml` and `newsfeed.security.jwt-secret` to `NewsFeedProperties.java` + `application.yaml`
- [x] T002 Create `JwtTokenValidator.java` in `src/main/java/com/example/newsfeedsystemdesign/edge/JwtTokenValidator.java`
- [x] T003 Update `SecurityConfig.java` to `@Profile("!perf")` using `JwtTokenValidator`
- [x] T004 Create `PerfSecurityConfig.java` (`@Profile("perf")`) in `src/main/java/com/example/newsfeedsystemdesign/edge/PerfSecurityConfig.java`
- [x] T005 Add `@ActiveProfiles("perf")` to `cucumber/java/com/example/newsfeedsystemdesign/bdd/CucumberSpringConfig.java`
- [x] T006 Create `JwtTokenValidatorTest.java` in `src/test/java/com/example/newsfeedsystemdesign/edge/JwtTokenValidatorTest.java`
