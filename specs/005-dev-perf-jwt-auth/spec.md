# Feature Specification: Default & Perf Profile Permissive JWT Auth

**Feature Branch**: `005-dev-perf-jwt-auth`

**Created**: 2026-12-22

**Status**: Draft

**Input**: User description: "I want a profile for default and perf, which allow any jwt token, since current perf profile and code does not support that"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Permissive JWT / Bearer Auth in `default` and `perf` Profiles (Priority: P1)

As a developer or performance engineer running the service in `default` or `perf` Spring profiles, I want any non-empty Bearer/JWT token in the `Authorization` header to be accepted as an authenticated principal so that local development, Cucumber BDD, and k6 load tests can run without an external identity provider.

**Why this priority**: Without permissive token acceptance in `default` and `perf`, local and load-test requests fail authentication.

**Independent Test**: Send `POST /v1/me/feed` and `GET /v1/me/feed` with `Authorization: Bearer <any-jwt-or-string>` under `default` and `perf` profiles and verify `201` / `200`, while missing/empty tokens return `401`.

**Acceptance Scenarios**:

1. **Given** the application is running with `default` or `perf` profile, **When** a request includes `Authorization: Bearer <any-token>`, **Then** the Edge authenticates the request using the token (or subject) as the principal.
2. **Given** a request with no `Authorization` header or an empty Bearer token, **When** calling `/v1/me/feed`, **Then** the Edge rejects with `401`.

---

### User Story 2 - Perf Profile Rate-Limit Relaxation (Priority: P2)

As a performance engineer running k6 load tests under the `perf` profile, I want the per-user rate limit relaxed so that high-throughput load tests do not trip `429` limits.

**Why this priority**: Ensures `perf` profile supports sustained load testing.

**Independent Test**: Run `k6 run load-tests/feed-load.js` against `--spring.profiles.active=perf` and verify `< 1%` `429` / error responses.

**Acceptance Scenarios**:

1. **Given** `perf` profile is active, **When** `k6` sends concurrent requests, **Then** `application-perf.yaml` configures `newsfeed.edge.rate-limit-per-minute` high enough to avoid throttling.

### Edge Cases

- What happens when an active profile is neither `default` nor `perf` (e.g., `prod`)? Permissive `SecurityConfig` is not active; strict JWT validation must be provided.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `SecurityConfig` MUST be annotated with `@Profile({"default", "perf"})` and accept any non-empty `Authorization: Bearer <token>` on `/v1/me/feed/**`.
- **FR-002**: Missing or blank Bearer tokens MUST still return `401`.
- **FR-003**: `application-perf.yaml` MUST configure `newsfeed.edge.rate-limit-per-minute` for load testing.

### Key Entities *(include if feature involves data)*

- **SecurityConfig**: Edge Spring Security configuration scoped to `default` and `perf` profiles.
- **application-perf.yaml**: Spring Boot `perf` profile configuration.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Requests with any non-empty Bearer/JWT token succeed (`200`/`201`) under both `default` and `perf` profiles.
- **SC-002**: Unauthenticated requests return `401` under both `default` and `perf` profiles.

## Assumptions

- `SecurityConfig` and `application-perf.yaml` are already implemented; this spec formalizes the requirement.
