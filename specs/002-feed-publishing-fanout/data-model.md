# Data Model: Feed Publishing & Fanout Flow

## Module-Owned Persistence & Ports

| Module | JPA Entity / Store | Public Port / Event |
|---|---|---|
| `identity` | `UserEntity`, `UserSettingsEntity` (`mutedUserIds`, `blockedUserIds`, `visibility`) | `UserQueryPort` |
| `socialgraph` | `RelationshipEntity` (`followerId`, `followeeId`, `createdAt`) | `SocialGraphPort` (`getFollowerIds`, `isCelebrity`) |
| `post` | `PostEntity` (`id`, `authorId`, `content`, `mediaUrls`, `createdAt`) + Post Cache | `PostCommandPort`, emits `PostPublished` |
| `fanout` | In-memory `MessageQueue` (`FanoutPostToUser`) | Consumes `PostPublished`, writes to `FeedWritePort` |
| `feed` | `TimelineEntryEntity` (`ownerId`, `postId`, `createdAt`) + Timeline Cache | `FeedWritePort` (`appendToTimeline`, capped at `maxTimelineSize`) |
| `notification` | `NotificationLogEntity` (`id`, `postId`, `authorId`, `createdAt`) | Consumes `PostPublished` |
