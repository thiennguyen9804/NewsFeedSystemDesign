# Implementation Plan: Real JWT Signature Validation & Perf Bypass Profile

**Branch**: `006-real-jwt-auth` | **Date**: 2026-12-24 | **Spec**: [spec.md](file:///home/hayashing/IdeaProjects/NewsFeedSystemDesign/specs/006-real-jwt-auth/spec.md)

**Input**: Feature specification from `/specs/006-real-jwt-auth/spec.md`

## Summary

Replace permissive default auth with real HS256 JWT signature + expiration validation (`@Profile("!perf")`) using `io.jsonwebtoken:jjwt` `0.12.6`, while isolating permissive Bearer token bypass to `@Profile("perf")` (`PerfSecurityConfig`) for `k6` load tests and Cucumber BDD (`@ActiveProfiles("perf")`).

## Technical Context

**Language/Version**: Java 25, Spring Boot 4.2.1, Spring Security, `jjwt` 0.12.6
**Primary Dependencies**: `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, `jjwt-jackson` (`0.12.6`)
**Storage**: N/A
**Testing**: Unit tests (`JwtTokenValidatorTest`) + Cucumber (`@ActiveProfiles("perf")`) + `k6` (`perf` profile)
**Target Platform**: JVM / Linux server
**Project Type**: Modular Monolith (Edge security)
**Constraints**: Default profile MUST NOT bypass JWT signature verification; `perf` profile MUST NOT be active in production

## Constitution Check

- **I–IV**: PASS — Security remains at the stateless API edge.
- **V**: PASS — Unit test under `src/test/java/`; Cucumber under `cucumber/`.

## Project Structure

```text
src/main/java/com/example/newsfeedsystemdesign/edge/
├── SecurityConfig.java          # @Profile("!perf") real JWT validation
├── PerfSecurityConfig.java      # @Profile("perf") permissive Bearer filter
└── JwtTokenValidator.java       # jjwt 0.12.6 HS256 parser/validator

src/test/java/com/example/newsfeedsystemdesign/edge/
└── JwtTokenValidatorTest.java   # Unit tests for valid, expired, tampered, unsigned JWTs
```
