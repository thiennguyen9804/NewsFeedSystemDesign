# Research: Feed Retrieval Flow (Read & Hydration)

## Decisions

1. **ISO-8601 Cursor Pagination**
   - `cursor` is parsed as `OffsetDateTime.parse(cursor)` (nullable). Items strictly older than `cursor` (`createdAt.isBefore(cursor)`) are returned; `next_cursor` is the ISO-8601 string of the last returned item, or `null` if no more items exist.
2. **Default Interaction State**
   - `FeedActions(false, false)` and `FeedCounters(0, 0)` until an interaction module is added.
3. **Batched Hydration**
   - `PostQueryPort.findPostsByIds(List<String>)` and `UserQueryPort.findAuthorSummaries(List<String>)` batch-fetch in one call each.
