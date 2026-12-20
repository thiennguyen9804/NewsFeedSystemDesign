# Quickstart: Feed Retrieval Flow (Read & Hydration)

## Manual Smoke Check

```bash
curl "http://localhost:8080/v1/me/feed?limit=20" \
  -H "Authorization: Bearer user-1"
```

Verify `200 OK` with `items` (reverse-chronological `HydratedFeedItem[]`) and `next_cursor`.
