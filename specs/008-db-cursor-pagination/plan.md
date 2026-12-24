# Implementation Plan: Database-Level Cursor & Limit Pagination

**Branch**: `008-db-cursor-pagination` | **Date**: 2026-12-24 | **Spec**: [spec.md](file:///home/hayashing/IdeaProjects/NewsFeedSystemDesign/specs/008-db-cursor-pagination/spec.md)

## Summary

Push `cursorTime` (`createdAt < cursorTime`) and `PageRequest.of(0, pageSize + 1)` down to `TimelineEntryRepository` and `PostRepository` / `PostQueryPort`, eliminating unbounded table scans in `FeedQueryPort.getHydratedFeed`.

## Technical Context

**Language/Version**: Java 25, Spring Data JPA (`Pageable` / `PageRequest`)
**Testing**: Update `FeedQueryServiceTest.java`
**Constraints**: Zero cross-module DB joins; `pageSize + 1` fetch for `hasMore` detection

## Constitution Check

- **I–V**: PASS — Bounded queries (Principle IV), unit test updated under `src/test/` (Principle V).
