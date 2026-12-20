# Quickstart: Feed Publishing & Fanout Flow

## Build & Verify

```bash
./mvnw clean compile
```

## Manual Smoke Check

1. Start the application: `./mvnw spring-boot:run`
2. Publish a post:
   ```bash
   curl -X POST http://localhost:8080/v1/me/feed \
     -H "Authorization: Bearer user-1" \
     -H "Content-Type: application/json" \
     -d '{"content":"Hello NewsFeed","media_urls":[]}'
   ```
3. Verify `201 Created` with `post_id` and `created_at`.
