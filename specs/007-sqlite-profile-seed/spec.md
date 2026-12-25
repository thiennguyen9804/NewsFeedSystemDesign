# Feature Specification: SQLite Profile, Dynamic Driver Dependency & Seed Script

**Feature Branch**: `007-sqlite-profile-seed`

**Created**: 2026-12-24

**Status**: Draft

**Input**: User description: "I want another profile name sqlite, using sqlite instead of h2, the app should dynamically load dep depending on profile, for sqlite profile, create a script to populating data"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Run Application with `sqlite` Profile (Priority: P1)

As a developer, I want a `sqlite` Spring profile that uses SQLite instead of H2 so that data persists locally in a SQLite database file.

**Why this priority**: Enables persistent local storage without external DB setup.

**Independent Test**: Run `./mvnw spring-boot:run -Psqlite -Dspring-boot.run.profiles=sqlite` and verify the app boots with SQLite datasource and Hibernate SQLite dialect.

**Acceptance Scenarios**:

1. **Given** `sqlite` profile is active, **When** the application starts, **Then** it connects to `jdbc:sqlite:./data/newsfeed.db` using `org.sqlite.JDBC` and Hibernate `SQLiteDialect`.
2. **Given** `default` profile is active, **When** the application starts, **Then** it continues using H2.

---

### User Story 2 - Dynamic Dependency Loading by Maven Profile (Priority: P2)

As a developer, I want Maven to dynamically include `sqlite-jdbc` + `hibernate-community-dialects` when building/running with `-Psqlite` (or keep H2 for default) so unused database drivers are not bundled unnecessarily.

**Why this priority**: Maven resolves dependencies at build/run time via Maven profiles (`<profiles>`), matching the requirement to dynamically load dependencies depending on profile.

**Independent Test**: Inspect `pom.xml` `<profiles>` for `sqlite` and verify `./mvnw compile -Psqlite` resolves `sqlite-jdbc` and `hibernate-community-dialects`.

**Acceptance Scenarios**:

1. **Given** Maven profile `-Psqlite`, **When** building or running, **Then** `org.xerial:sqlite-jdbc` and `org.hibernate.orm:hibernate-community-dialects` are on the classpath.

---

### User Story 3 - Seed Data Script for `sqlite` Profile (Priority: P3)

As a developer, I want a data-seeding script for the `sqlite` profile so that users, relationships, settings, and sample posts are populated for immediate testing.

**Why this priority**: Provides ready-to-query data in SQLite without manual inserts.

**Independent Test**: Run the seed script (or start with `sqlite` profile) and verify sample users, relationships, and posts exist in SQLite.

**Acceptance Scenarios**:

1. **Given** the `sqlite` profile, **When** the seed script runs, **Then** sample `users`, `user_settings`, `relationships`, and `posts` are populated idempotently.

### Edge Cases

- What happens if `./data/` directory does not exist? SQLite or the seed script creates `./data/` before opening `newsfeed.db`.
- What happens if the seed script runs multiple times? Inserts are idempotent (`INSERT OR IGNORE` / `ON CONFLICT DO NOTHING`).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `pom.xml` MUST define a `sqlite` Maven profile (`-Psqlite`) that dynamically includes `org.xerial:sqlite-jdbc` and `org.hibernate.orm:hibernate-community-dialects`.
- **FR-002**: `src/main/resources/application-sqlite.yaml` MUST configure `spring.datasource.url` (`jdbc:sqlite:./data/newsfeed.db`), `driver-class-name: org.sqlite.JDBC`, and Hibernate `SQLiteDialect`.
- **FR-003**: A seed script (`../../src/main/resources/data-sqlite.sql` or `scripts/seed-sqlite.sh`) MUST populate sample `users`, `user_settings`, `relationships`, and `posts` idempotently.

### Key Entities *(include if feature involves data)*

- **application-sqlite.yaml**: Spring `sqlite` profile datasource & JPA config.
- **scripts/data-sqlite.sql** & **scripts/seed-sqlite.sh**: Idempotent SQLite seed script.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: `./mvnw compile -Psqlite` succeeds with SQLite driver and dialect resolved.
- **SC-002**: Seed script populates sample data into `./data/newsfeed.db` without errors on repeated runs.

## Assumptions

- `sqlite3` CLI or `sqlite-jdbc` is available when running the seed script.
