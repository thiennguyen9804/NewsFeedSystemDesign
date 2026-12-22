# Implementation Plan: Default & Perf Profile Permissive JWT Auth

**Branch**: `005-dev-perf-jwt-auth` | **Date**: 2026-12-22 | **Spec**: [spec.md](file:///home/hayashing/IdeaProjects/NewsFeedSystemDesign/specs/005-dev-perf-jwt-auth/spec.md)

## Summary

Scope `SecurityConfig` to `@Profile({"default", "perf"})` so any non-empty Bearer/JWT token authenticates `/v1/me/feed/**`, and configure `application-perf.yaml` with `newsfeed.edge.rate-limit-per-minute: 10000`.

## Technical Context

**Language/Version**: Java 25, Spring Boot 4.2.1, Spring Security
**Testing**: Verified via existing unit + Cucumber BDD + k6 load tests
**Constraints**: Stateless edge authentication; no domain module changes

## Constitution Check

- **I–V**: PASS — Edge-only security configuration; no cross-module changes.
