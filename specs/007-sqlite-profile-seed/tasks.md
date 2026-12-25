---

description: "Task list for SQLite Profile, Dynamic Driver Dependency & Seed Script"
---

# Tasks: SQLite Profile, Dynamic Driver Dependency & Seed Script

**Input**: Design documents from `/specs/007-sqlite-profile-seed/`

- [x] T001 Add `sqlite` Maven `<profile>` (`sqlite-jdbc` + `hibernate-community-dialects`) to `pom.xml`
- [x] T002 Create `src/main/resources/application-sqlite.yaml` with SQLite datasource and `SQLiteDialect`
- [x] T003 Create `../../src/main/resources/data-sqlite.sql` and `scripts/seed-sqlite.sh` (idempotent seed data for `users`, `user_settings`, `relationships`, `posts`)
