# Research: Cache-Backed Feed Timeline

## Decision: Use the existing cache abstraction for feed-owned timeline values

- **Decision**: Store a typed, feed-owned cached timeline value per owner through `CacheClient`; do not cache post ORM entities.
- **Rationale**: The timeline owns post references and timestamps, while post hydration remains the post module's responsibility. Typed values avoid coupling cached state to ORM lifecycle and keep the feed module's cache keyspace under its ownership.
- **Alternatives considered**: Keep using `TimelineEntryEntity` as the cached value; rejected because it couples transient cache state to JPA mapping. Add a new cache product; rejected because the existing abstraction is already the project boundary and product selection is out of scope.

## Decision: Add atomic per-key mutation to the cache abstraction

- **Decision**: Extend `CacheClient` with `update(String key, Class<T> type, Supplier<T> initialValue, UnaryOperator<T> mutation)`, returning the updated value. Implement the current in-memory adapter with `ConcurrentHashMap.compute`; require equivalent per-key atomicity from future adapters.
- **Rationale**: Fanout handlers are asynchronous and can append multiple entries for one owner concurrently. A separate cache `get` followed by `put` can lose updates. The cache abstraction is the existing replaceable boundary, so atomicity belongs behind it.
- **Alternatives considered**: Unsynchronized read-modify-write; rejected because concurrent append can overwrite another append. Synchronize only in `FeedWriteService`; rejected because it does not guarantee atomicity across service instances. Add a feed-specific cache adapter; rejected as unnecessary for the current shared cache abstraction.

## Decision: Treat cache miss as empty and never use timeline database fallback

- **Decision**: Missing owner timeline yields no timeline entries; timeline reads and writes do not call `TimelineEntryRepository`.
- **Rationale**: This directly follows FR-001, FR-002, and FR-005, and keeps cache as the requested timeline source of truth.
- **Alternatives considered**: Load missing data from the database; rejected because it violates the requested cache-only timeline access. Backfill existing rows during migration; out of scope under the current specification.

## Decision: Keep public feed contract and non-timeline sources unchanged

- **Decision**: Apply cursor and bounded page selection to cached timeline entries, then retain current post hydration, visibility filtering, celebrity-post lookup, and response format.
- **Rationale**: The requested change concerns timeline storage only; unrelated sources and feed behavior should remain stable.
- **Alternatives considered**: Move post content or celebrity posts into the cache; rejected because neither is required by the feature.

## Known operational constraint

The current in-memory `CacheClient` loses all cached values on process restart. As specified, cache misses produce empty timeline portions. Durable cache selection, persistence migration, and cache warmup are not part of this feature.
