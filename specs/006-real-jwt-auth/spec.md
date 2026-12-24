# Feature Specification: Real JWT Signature Validation & Perf Bypass Profile

**Feature Branch**: `006-real-jwt-auth`

**Created**: 2026-12-24

**Status**: Draft

**Input**: User description: "Implement real JWT signature validation and parsing for the authentication flow—do not hardcode or bypass security in the default profile. However, either create a separate profile/environment configuration that bypasses JWT verification or injects enough mock users principal so we can run load tests without token generation overhead"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Real JWT Signature Validation in Default Profile (Priority: P1)

As a security-conscious system owner, I want the `default` profile to validate JWT signatures, expiration, and claims (`sub` as `userId`) on `/v1/me/feed/**` so that forged, expired, or unsigned tokens are rejected with `401`.

**Why this priority**: Production/default security must never bypass signature verification.

**Independent Test**: Send requests to `/v1/me/feed` under the `default` profile with: (1) a valid signed JWT -> `200`/`201`, (2) an unsigned/tampered/expired JWT -> `401`, (3) no token -> `401`.

**Acceptance Scenarios**:

1. **Given** the `default` profile is active, **When** a request carries a valid signed JWT in `Authorization: Bearer <jwt>`, **Then** the Edge verifies the signature and expiration and sets `Authentication.getName()` to the JWT `sub` claim.
2. **Given** the `default` profile is active, **When** a request carries an invalid, tampered, expired, or unsigned token, **Then** the Edge rejects the request with `401`.

---

### User Story 2 - Separate `perf` Profile for Load Testing Without Token Overhead (Priority: P2)

As a performance engineer running `k6` load tests, I want a separate `perf` profile that bypasses JWT signature verification (accepting any non-empty Bearer token as the `userId` principal) so load tests can run without per-request JWT signing overhead.

**Why this priority**: Keeps load-test execution fast while isolating the bypass strictly to the `perf` profile.

**Independent Test**: Start the app with `--spring.profiles.active=perf`, send `Authorization: Bearer load-user-1`, and verify `200`/`201`.

**Acceptance Scenarios**:

1. **Given** the `perf` profile is active, **When** a request carries `Authorization: Bearer <userId>`, **Then** the Edge authenticates the principal without JWT signature verification.
2. **Given** the `perf` profile is NOT active, **When** a non-JWT string is sent, **Then** the Edge rejects it with `401`.

### Edge Cases

- What happens if a valid JWT has a missing or blank `sub` claim? Reject with `401`.
- What happens if the signing secret is configured via environment variable / `application.yaml`? Default profile reads `newsfeed.security.jwt-secret` (with a safe dev default or env override).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Default security configuration (`@Profile("!perf")`) MUST validate JWT signatures (HMAC-SHA256 / HS256) and expiration (`exp`), extracting `sub` as `Authentication.getName()`.
- **FR-002**: Invalid, expired, or unsigned tokens MUST be rejected with `401` in the `default` profile.
- **FR-003**: A separate `perf` security configuration (`@Profile("perf")`) MUST bypass JWT signature verification and accept any non-empty Bearer token as the `userId` principal.
- **FR-004**: `newsfeed.security.jwt-secret` MUST be configurable via `application.yaml` / environment variables.

## Clarifications

### Session 2026-12-24

- Q: Which JWT implementation should be used for signature validation and parsing? → A: `io.jsonwebtoken:jjwt` `0.12.6` (HS256 parsing/validation).
- Q: How should Cucumber BDD tests authenticate after real JWT validation is enabled in the default profile? → A: Use `@ActiveProfiles("perf")` in `CucumberSpringConfig`.

### Key Entities *(include if feature involves data)*

- **JwtSecurityConfig** (`@Profile("!perf")`): Real JWT validation filter/resource-server config.
- **PerfSecurityConfig** (`@Profile("perf")`): Permissive Bearer filter for load testing.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Unsigned or tampered tokens return `401` in `default` profile.
- **SC-002**: Valid signed JWTs authenticate with `sub` as `userId` in `default` profile.
- **SC-003**: `k6` load tests pass under `perf` profile without JWT signing overhead.

## Assumptions

- Uses HS256 symmetric signing (`newsfeed.security.jwt-secret`) via `jjwt` or Spring Security's `NimbusJwtDecoder` / `spring-boot-starter-oauth2-resource-server` (or standard `javax.crypto.Mac` / `jjwt`).
- Cucumber BDD tests can either run under `perf` profile or generate signed JWTs for `default` profile.
