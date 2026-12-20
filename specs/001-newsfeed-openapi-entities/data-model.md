# Data Model: NewsFeed OpenAPI Entities

## Bounded Contexts & Owned Schemas

| Module | Schema | Key Fields | Cross-Module Refs |
|---|---|---|---|
| **Post** | `Post` | `id`, `author_id`, `content`, `media_urls`, `created_at` | `author_id` (Identity) |
| **Post** | `CreatePostRequest` | `content`, `media_urls` | — |
| **Post** | `CreatePostResponse` | `post_id`, `created_at` | `post_id` (Post) |
| **Feed** | `TimelineEntry` | `owner_id`, `post_id`, `created_at` | `owner_id` (Identity), `post_id` (Post) |
| **Feed** | `HydratedFeedItem` | `post_id`, `author` (`AuthorSummary`), `content`, `media_urls`, `created_at`, `actions`, `counters` | `post_id` (Post), `author.id` (Identity) |
| **Feed** | `FeedPageResponse` | `items` (`HydratedFeedItem[]`), `next_cursor` (`string \| null`) | — |
| **Identity** | `UserProfile` | `id`, `username`, `avatar_url` | — |
| **Identity** | `UserSettings` | `user_id`, `muted_user_ids`, `blocked_user_ids`, `visibility` | `user_id`, `muted_user_ids`, `blocked_user_ids` (Identity) |
| **Social Graph** | `Relationship` | `follower_id`, `followee_id`, `is_celebrity`, `created_at` | `follower_id`, `followee_id` (Identity) |
| **Events** | `PostPublished` | `event_id`, `post_id`, `author_id`, `created_at` | `post_id` (Post), `author_id` (Identity) |
| **Events** | `FanoutPostToUser` | `post_id`, `recipient_id`, `created_at` | `post_id` (Post), `recipient_id` (Identity) |
| **Edge** | `ErrorResponse` | `code`, `message` | — |
