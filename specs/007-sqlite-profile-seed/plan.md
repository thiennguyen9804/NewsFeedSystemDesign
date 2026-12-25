# Implementation Plan: SQLite Profile, Dynamic Driver Dependency & Seed Script

**Branch**: `007-sqlite-profile-seed` | **Date**: 2026-12-24 | **Spec**: [spec.md](file:///home/hayashing/IdeaProjects/NewsFeedSystemDesign/specs/007-sqlite-profile-seed/spec.md)

## Summary

Add a `sqlite` Maven profile in `pom.xml` (`org.xerial:sqlite-jdbc` + `org.hibernate.orm:hibernate-community-dialects`), `src/main/resources/application-sqlite.yaml` (`jdbc:sqlite:./data/newsfeed.db`, `SQLiteDialect`), and an idempotent seed script (`../../src/main/resources/data-sqlite.sql` + `scripts/seed-sqlite.sh`).

## Technical Context

**Language/Version**: Java 25, Spring Boot 4.2.1, SQLite (`sqlite-jdbc` 3.49.1.0), `hibernate-community-dialects`
**Storage**: SQLite (`./data/newsfeed.db`) when `sqlite` profile active; H2 otherwise
**Constraints**: Idempotent seed inserts (`INSERT OR IGNORE`); `ddl-auto: update` for `sqlite`

## Constitution Check

- **I–V**: PASS — No cross-module changes; profile-isolated datasource & seed script.
