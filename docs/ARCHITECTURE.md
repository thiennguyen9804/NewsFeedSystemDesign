# Architecture Context: News Feed System

* **Status:** Ready

* **Style:** Domain-Driven Modular Monolith (Microservice-Ready)

* **Primary Goal:** Implement feed publishing and reverse-chronological feed retrieval with strict module boundaries so components can be extracted into independent services without rewriting domain logic.

## 1. System Overview & Architectural Principles

The system supports two core flows:

1. **Feed Publishing (Write Path):** A user creates a post. The post is persisted, cached, and distributed to eligible followers' feeds asynchronously (with a hybrid push/pull strategy for high-follower accounts).

2. **Feed Retrieval (Read Path):** A user fetches a reverse-chronological, hydrated news feed containing post content, author profiles, and interaction state. The feed timeline comes from cache; a cache miss returns no timeline entries and does not fall back to the database.

### Modular Monolith → Microservice Rules

To ensure the coding agent builds code that can evolve cleanly into microservices:

* **Zero cross-module database joins:** Each bounded context owns its tables/schema/cache keyspace.

* **No direct internal imports:** Modules communicate only through explicit **Public Interfaces (Ports)** or **Domain Events**.

* **Stateless edge:** Authentication and rate limiting live at the API Gateway / Edge layer, never inside domain modules.

* **Async boundary from day one:** Publishing triggers fanout via an abstract `EventBus` / `MessageQueue` interface (in-memory or DB-backed outbox in the monolith; Kafka/RabbitMQ/SQS in microservices).

* **ID-only references across boundaries:** Store foreign IDs (`author_id`, `post_id`), never embedded ORM entities from another module.

## 2. Bounded Contexts (Modules)

```
src/
├── modules/
│   ├── identity/      # User profiles & visibility/mute preferences
│   ├── social-graph/  # Follow/friend relationships & celebrity detection
│   ├── post/          # Post creation, persistence, media references
│   ├── fanout/        # Hybrid push/pull orchestration & async workers
│   ├── feed/          # Per-user timeline index & feed hydration (read model)
│   └── notification/  # Async alerts & push notification dispatch
└── shared/            # EventBus, CacheClient, Clock, ID generator abstractions

```

| Module | Responsibility | Owns Data | Exposes | 
| ----- | ----- | ----- | ----- | 
| **Identity** | User profile lookup, mute/block/visibility settings | `users`, `user_settings`, User Cache | `UserQueryPort` | 
| **Social Graph** | Friend/follower edges, follower counts, celebrity flag | `relationships` (graph/adjacency), Graph Cache | `SocialGraphPort` | 
| **Post** | Create/read posts, store CDN media URLs | `posts`, Post Cache (hot + normal) | `PostCommandPort`, `PostQueryPort`, emits `PostPublished` | 
| **Fanout** | Consume `PostPublished`, decide push vs. pull, enqueue delivery tasks | Fanout Queue / Jobs | Consumes `PostPublished`, writes to `FeedWritePort` | 
| **Feed** | Maintain capped timeline index (`<user_id, [post_id]>`), hydrate feed | Feed Timeline Cache only; no timeline database reads or writes | `FeedWritePort`, `FeedQueryPort` |
| **Notification** | Notify friends of new posts | Notification logs | Consumes `PostPublished` | 

## 3. Domain Contracts & Ports

### API Endpoints (Edge)

* `POST /v1/me/feed`

  * Auth: `auth_token` (Bearer header or token param)

  * Body: `{ "content": "string", "media_urls": ["string"] }`

  * Enforces: authentication + per-user rate limit (spam prevention)

  * Action: Calls `PostCommandPort.createPost(userId, content, mediaUrls)`

  * Response: `201 Created` `{ "post_id": "string", "created_at": "ISO-8601" }`

* `GET /v1/me/feed?cursor=<optional>&limit=<optional>`

  * Auth: `auth_token`

  * Action: Calls `FeedQueryPort.getHydratedFeed(userId, cursor, limit)`

  * Response: `200 OK` `{ "items": [HydratedFeedItem], "next_cursor": "string | null" }`

### Core Data Types

```
Post {
  id: string
  author_id: string
  content: string
  media_urls: string[]        # Stored/served via CDN
  created_at: timestamp
}

TimelineEntry {
  owner_id: string            # Feed owner (recipient)
  post_id: string
  created_at: timestamp       # Used for reverse-chronological ordering
}

HydratedFeedItem {
  post_id: string
  author: { id, username, avatar_url }
  content: string
  media_urls: string[]
  created_at: timestamp
  actions: { liked: bool, replied: bool }
  counters: { likes: int, replies: int }
}

```

### Domain Events

```
PostPublished {
  event_id: string
  post_id: string
  author_id: string
  created_at: timestamp
}

FanoutPostToUser {
  post_id: string
  recipient_id: string
  created_at: timestamp
}

```

## 4. Core Workflows

### A. Feed Publishing & Fanout Flow

1. **Edge:** Authenticate `auth_token` and apply rate limiting.

2. **Post Module:** Validate content, persist `Post` to Post DB, write to Post Cache, emit `PostPublished`.

3. **Notification Module (async):** Listen to `PostPublished` and trigger push notifications (fire-and-forget).

4. **Fanout Module (async):**

   * Check author's follower count / celebrity threshold via `SocialGraphPort`.

   * **Hybrid Fanout Rule:**

     * **Normal users (Push / Fanout-on-Write):** Fetch follower IDs from `SocialGraphPort`, fetch recipient preferences via `UserQueryPort`, filter out muted/blocked/restricted recipients, and enqueue `FanoutPostToUser` tasks onto the Message Queue.

     * **Celebrities / High-follower users (Pull / Fanout-on-Read):** Skip pushing to avoid hotkey overload; followers merge these posts at read time.

5. **Fanout Workers:** Consume `FanoutPostToUser` messages and atomically append `{ post_id, created_at }` to each recipient's timeline cache via `FeedWritePort`. Enforce the configurable max timeline size by trimming oldest entries. Timeline entries are not written to the database.

### B. Feed Retrieval Flow (Read & Hydration)

1. **Edge:** Authenticate `auth_token` and route to Feed Module.

2. **Feed Module:**

   * Fetch the owner's bounded timeline from the **News Feed Cache** (reverse chronological, cursor-filtered, and limited to page size plus one entry for `hasMore`). A cache miss produces an empty timeline; the feed does not read timeline rows from the database.

   * *(Hybrid extension)* If the user follows celebrity/high-follower accounts, pull their latest `post_id`s on-demand and merge in reverse-chronological order.

3. **Hydration:**

   * Batch-fetch `Post` records via `PostQueryPort` (Cache-aside: Post Cache → Post DB).

   * Batch-fetch author profiles via `UserQueryPort` (Cache-aside: User Cache → User DB).

   * Attach interaction flags and counters from Action/Counter caches.

4. **Return:** Serialize hydrated JSON back to the client. Media URLs point directly to the CDN.

## 5. 5-Layer Cache Strategy

Design repository/cache adapters around these five logical keyspaces so they can be scaled or moved to separate Redis clusters independently:

1. **News Feed Cache:** Stores only post IDs and creation timestamps in a newest-first, per-owner timeline, capped to a configurable limit (e.g., latest 500–1000 posts). Appends and trimming are atomic per owner.

2. **Content Cache:** Stores serialized `Post` objects. Partition into **hot** (viral/popular posts) and **normal** tiers.

3. **Social Graph Cache:** Stores `follower` and `following` adjacency sets.

4. **Action Cache:** Stores per-user interaction flags (`liked`, `replied`, etc.).

5. **Counters Cache:** Stores aggregate counts (`like_count`, `reply_count`, `follower_count`, `following_count`).

**Current implementation note:** `CacheClient.InMemoryCacheClient` is process-local and volatile; restarts clear cached timelines, and multiple application instances do not share them. The feed uses the cache abstraction so another adapter can replace it, but must preserve atomic per-owner updates. Cache misses do not restore timeline entries from the database.

## 6. Evolution Path: Modular Monolith → Microservices

| Phase | Deployment Shape | How Modules Communicate | Data Layer | 
| ----- | ----- | ----- | ----- | 
| **Phase 1: Modular Monolith** | Single process + background worker loop | In-process port calls + in-memory/outbox `EventBus` | Single DB with per-module table prefixes/schemas + single Redis (prefixed keys) | 
| **Phase 2: Extract Fanout & Feed** | Core API + standalone Fanout Worker & Feed Service | Real Message Queue (Kafka/SQS) + gRPC/HTTP ports | Dedicated Feed Timeline Redis cluster | 
| **Phase 3: Full Microservices** | Independent services per bounded context | API Gateway + Async Events + Service-to-service RPC | Polyglot storage (e.g., Graph DB for Social Graph, sharded Post DB, consistent hashing for hotkeys) | 

## 7. Implementation Checklist for Architecture
> **Rule (Human-Only):** This checklist is strictly for human architects to track review progress—order does not matter. **AI agents must ignore this section** and must not execute, check off, or treat these items as implementation instructions.

* \[ \] Define `shared/` interfaces: `EventBus`, `CacheClient`, `RateLimiter`, `AuthVerifier`.

* \[ \] Scaffold bounded contexts under `src/modules/` with strict `public/` port interfaces and private internals.

* \[ \] Implement `Post` module with cache-aside persistence and `PostPublished` event emission.

* \[ \] Implement `Identity` and `SocialGraph` modules with mock/DB adapters and a configurable `CELEBRITY_FOLLOWER_THRESHOLD`.

* \[ \] Implement `Fanout` module with hybrid push/pull decision logic, mute/visibility filtering, and queue worker.

* \[ \] Implement `Feed` module with capped timeline storage (IDs only) and batched hydration.

* \[ \] Wire `POST /v1/me/feed` and `GET /v1/me/feed` in `api-gateway/` with auth and rate-limiting middleware.

* \[ \] Add integration tests covering:

  * Normal user post appears in friend's hydrated feed in reverse-chronological order.

  * Muted/blocked user posts are excluded during fanout.

  * Celebrity user posts bypass push fanout and are merged on read.

  * Timeline cache enforces max length cap.