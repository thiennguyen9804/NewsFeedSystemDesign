# Data Model: Cache-Backed Feed Timeline

## CachedTimeline

Represents one owner's timeline value stored in the feed module's cache.

| Field | Type | Constraints |
|---|---|---|
| `ownerId` | string | Required; identifies the timeline owner and cache key |
| `entries` | ordered collection of `TimelineEntry` | Required; newest-first; no more than configured maximum |

## TimelineEntry

Represents an owner's reference to a post.

| Field | Type | Constraints |
|---|---|---|
| `postId` | string | Required; identifier only, not an embedded post |
| `createdAt` | timestamp | Required; used for reverse-chronological ordering and cursor comparison |

## Relationships and behavior

- Each `CachedTimeline` belongs to one owner and contains zero or more `TimelineEntry` values.
- An append is an atomic per-owner update, places the new entry before entries with equal timestamps, orders entries newest-first, and retains at most the configured maximum.
- A read selects entries older than a supplied cursor when present, then returns no more than the requested bounded page.
- A cache miss is represented as an empty timeline.
- Post content and author details are hydrated through existing module contracts and are not stored in `CachedTimeline`.

## Cache identity

The feed module uses one cache key per owner, with the stable prefix `feed:timeline:` followed by the owner identifier.
