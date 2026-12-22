---

description: "Task list for Default & Perf Profile Permissive JWT Auth"
---

# Tasks: Default & Perf Profile Permissive JWT Auth

**Input**: Design documents from `/specs/005-dev-perf-jwt-auth/`

- [x] T001 Add `@Profile({"default", "perf"})` to `SecurityConfig` in `src/main/java/com/example/newsfeedsystemdesign/edge/SecurityConfig.java`
- [x] T002 Add `newsfeed.edge.rate-limit-per-minute: 10000` in `src/main/resources/application-perf.yaml`
