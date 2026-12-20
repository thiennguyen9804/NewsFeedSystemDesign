# Data Model: Feed Retrieval Flow (Read & Hydration)

## Ports & Entities

| Module | Addition | Purpose |
|---|---|---|
| `identity` | `UserEntity`, `UserRepository`, `UserQueryPort.findAuthorSummaries(List<String>)` | Batch-fetch `AuthorSummary` (`id`, `username`, `avatar_url`) |
| `socialgraph` | `SocialGraphPort.getFollowedCelebrityIds(String userId)` | Identify followed celebrities for read-time merge |
| `post` | `PostQueryPort` (`findPostsByIds`, `findRecentPostsByAuthors`) | Batch-fetch posts & recent celebrity posts |
| `feed` | `FeedQueryPort.getHydratedFeed(userId, cursor, limit)` | Merge timeline + celebrity posts, filter, paginate, hydrate `FeedPageResponse` |
| `edge` | `FeedController.getFeed` (`GET /v1/me/feed`) | Auth + delegate to `FeedQueryPort` |
